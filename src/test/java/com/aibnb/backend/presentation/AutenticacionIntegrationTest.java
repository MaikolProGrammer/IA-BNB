package com.aibnb.backend.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;
import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Flujo completo de autenticación contra la app real (H2 + seeders):
 * admin@system.com / Admin2026 es dueño del apartamento y user@system.com / User2026 de la cabaña.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutenticacionIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CuentaUsuarioRepository cuentas;
    @Autowired InmuebleRepository inmuebles;
    @Autowired PublicacionRepository publicaciones;
    @Autowired TipoDocumentoRepository tiposDocumento;

    // ---------- acceso público ----------

    @Test
    void visitante_puedeVerCatalogoLoginYRegistro() throws Exception {
        for (String ruta : List.of("/", "/explorar", "/login", "/register")) {
            mvc.perform(get(ruta)).andExpect(status().isOk());
        }
    }

    @Test
    void visitante_puedeVerElDetalleDeUnaPublicacion() throws Exception {
        Publicacion p = publicaciones.findAll().get(0);
        mvc.perform(get("/publicaciones/" + p.getId())).andExpect(status().isOk());
    }

    // ---------- rutas protegidas ----------

    @Test
    void visitante_esRedirigidoAlLoginEnRutasDeArrendador() throws Exception {
        for (String ruta : List.of("/arrendador/inmuebles", "/inmuebles/nuevo", "/inmuebles/1/editar")) {
            mvc.perform(get(ruta))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void visitante_noPuedeCrearNiEliminarSinSesion() throws Exception {
        mvc.perform(post("/inmuebles/nuevo").with(csrf())).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
        mvc.perform(post("/arrendador/inmuebles/1/eliminar").with(csrf())).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // ---------- login ----------

    @Test
    void login_conCredencialesValidas_creaSesionYVaAlPanel() throws Exception {
        mvc.perform(formLogin("/login").user("admin@system.com").password("Admin2026"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/arrendador/inmuebles"))
                .andExpect(authenticated().withUsername("admin@system.com").withRoles("ARRENDADOR"));
    }

    @Test
    void login_ignoraMayusculasYEspaciosDelCorreo() throws Exception {
        mvc.perform(formLogin("/login").user("  Admin@System.COM ").password("Admin2026"))
                .andExpect(redirectedUrl("/arrendador/inmuebles"))
                .andExpect(authenticated());
    }

    @Test
    void login_conContrasenaIncorrecta_noCreaSesion() throws Exception {
        mvc.perform(formLogin("/login").user("admin@system.com").password("incorrecta"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    void login_conCorreoInexistente_dalaMismaRespuestaQueContrasenaIncorrecta() throws Exception {
        // el mensaje no revela cuál de los dos datos falló
        mvc.perform(formLogin("/login").user("nadie@system.com").password("Admin2026"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    void login_conCuentaNoActiva_noEntra() throws Exception {
        CuentaUsuario cuenta = cuentas.findByCorreo("user@system.com").orElseThrow();
        cuenta.setEstado(EstadoCuenta.BLOQUEADA);
        cuentas.saveAndFlush(cuenta);

        mvc.perform(formLogin("/login").user("user@system.com").password("User2026"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    void login_registraElUltimoAcceso() throws Exception {
        mvc.perform(formLogin("/login").user("admin@system.com").password("Admin2026"));
        assertNotNull(cuentas.findByCorreo("admin@system.com").orElseThrow().getUltimoAccesoEn());
    }

    @Test
    void login_volviendoALaPaginaQueSeIntentoAbrir() throws Exception {
        MockHttpSession sesion = (MockHttpSession) mvc.perform(get("/inmuebles/nuevo"))
                .andExpect(redirectedUrl("/login"))
                .andReturn().getRequest().getSession();

        mvc.perform(post("/login").with(csrf()).session(sesion)
                        .param("username", "admin@system.com").param("password", "Admin2026"))
                .andExpect(redirectedUrl("http://localhost/inmuebles/nuevo?continue"));
    }

    @Test
    void login_conSesionIniciada_accedeAlPanelYSoloVeSusInmuebles() throws Exception {
        MockHttpSession sesion = (MockHttpSession) mvc.perform(
                        formLogin("/login").user("admin@system.com").password("Admin2026"))
                .andReturn().getRequest().getSession();

        String html = mvc.perform(get("/arrendador/inmuebles").session(sesion))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("Apartamento Moderno Zona Norte"));
        assertTrue(!html.contains("Cabaña Campestre en la Montaña"), "no debe listar inmuebles de otro arrendador");
        assertTrue(html.contains("action=\"/logout\""), "el header con sesión ofrece cerrar sesión");
    }

    @Test
    void usuarioLogueado_yaNoVeLaPantallaDeLogin() throws Exception {
        mvc.perform(get("/login").with(user(detalles("admin@system.com"))))
                .andExpect(redirectedUrl("/arrendador/inmuebles"));
    }

    // ---------- logout ----------

    @Test
    void logout_porPost_cierraLaSesion() throws Exception {
        MockHttpSession sesion = (MockHttpSession) mvc.perform(
                        formLogin("/login").user("admin@system.com").password("Admin2026"))
                .andReturn().getRequest().getSession();

        mvc.perform(post("/logout").session(sesion).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"));

        assertTrue(sesion.isInvalid());
        mvc.perform(get("/arrendador/inmuebles").session(sesion))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void logout_sinTokenCsrf_esRechazado() throws Exception {
        mvc.perform(post("/logout").with(user(detalles("admin@system.com"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void logout_porGet_noCierraLaSesion() throws Exception {
        mvc.perform(get("/logout").with(user(detalles("admin@system.com"))))
                .andExpect(result -> assertTrue(
                        result.getResponse().getRedirectedUrl() == null
                                || !result.getResponse().getRedirectedUrl().contains("logout")));
    }

    @Test
    void login_sinTokenCsrf_esRechazado() throws Exception {
        mvc.perform(post("/login").param("username", "admin@system.com").param("password", "Admin2026"))
                .andExpect(status().isForbidden());
    }

    // ---------- registro -> login ----------

    @Test
    void registro_yLuegoLogin_conLaCuentaNueva() throws Exception {
        Long tipoDoc = tiposDocumento.findByCodigo("CC").orElseThrow().getId();

        mvc.perform(post("/register").with(csrf())
                        .param("nombres", "Camila").param("apellidos", "Restrepo")
                        .param("correo", "Camila.R@Correo.com")
                        .param("tipoDocumentoId", String.valueOf(tipoDoc))
                        .param("numeroDocumento", "123456789")
                        .param("contrasena", "Segura#2026").param("confirmarContrasena", "Segura#2026")
                        .param("aceptaTerminos", "true"))
                .andExpect(redirectedUrl("/login?registered"));

        CuentaUsuario nueva = cuentas.findByCorreo("camila.r@correo.com").orElseThrow();
        assertTrue(nueva.getHashContrasena().startsWith("$2"), "la contraseña se guarda con BCrypt");

        mvc.perform(formLogin("/login").user("CAMILA.R@correo.com").password("Segura#2026"))
                .andExpect(redirectedUrl("/arrendador/inmuebles"))
                .andExpect(authenticated().withUsername("camila.r@correo.com"));
    }

    @Test
    void registro_conCorreoYaRegistrado_noCreaOtraCuenta() throws Exception {
        long antes = cuentas.count();
        Long tipoDoc = tiposDocumento.findByCodigo("CC").orElseThrow().getId();

        mvc.perform(post("/register").with(csrf())
                        .param("nombres", "Otro").param("apellidos", "Usuario")
                        .param("correo", "ADMIN@system.com")
                        .param("tipoDocumentoId", String.valueOf(tipoDoc))
                        .param("numeroDocumento", "555555555")
                        .param("contrasena", "Segura#2026").param("confirmarContrasena", "Segura#2026")
                        .param("aceptaTerminos", "true"))
                .andExpect(status().isOk());

        assertEquals(antes, cuentas.count());
    }

    // ---------- autorización por propiedad ----------

    @Test
    void arrendador_puedeEditarSuInmueble() throws Exception {
        Inmueble propio = inmuebleDe("admin@system.com");
        mvc.perform(get("/inmuebles/" + propio.getId() + "/editar").with(user(detalles("admin@system.com"))))
                .andExpect(status().isOk());
    }

    @Test
    void arrendador_noPuedeAbrirElFormularioDeEdicionDeOtro() throws Exception {
        Inmueble ajeno = inmuebleDe("user@system.com");
        mvc.perform(get("/inmuebles/" + ajeno.getId() + "/editar").with(user(detalles("admin@system.com"))))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));
    }

    @Test
    void arrendador_noPuedeEliminarLaPublicacionDeOtro() throws Exception {
        Inmueble ajeno = inmuebleDe("user@system.com");
        Publicacion publicacion = publicaciones.findByInmuebleId(ajeno.getId()).get(0);

        mvc.perform(post("/arrendador/inmuebles/" + publicacion.getId() + "/eliminar")
                        .with(user(detalles("admin@system.com"))).with(csrf()))
                .andExpect(redirectedUrl("/arrendador/inmuebles"));

        assertTrue(publicaciones.existsById(publicacion.getId()), "la publicación ajena debe seguir existiendo");
    }

    @Test
    void panel_ignoraUnArrendadorIdEnLaUrl() throws Exception {
        Inmueble ajeno = inmuebleDe("user@system.com");
        String html = mvc.perform(get("/arrendador/inmuebles")
                        .param("arrendadorId", String.valueOf(ajeno.getArrendador().getId()))
                        .with(user(detalles("admin@system.com"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(!html.contains("Cabaña Campestre en la Montaña"));
    }

    // ---------- utilidades ----------

    private CuentaUsuarioDetails detalles(String correo) {
        return new CuentaUsuarioDetails(cuentas.findByCorreo(correo).orElseThrow());
    }

    private Inmueble inmuebleDe(String correo) {
        return inmuebles.findAll().stream()
                .filter(i -> correo.equals(i.getArrendador().getCuentaUsuario().getCorreo()))
                .findFirst().orElseThrow();
    }
}
