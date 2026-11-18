package com.aibnb.backend.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** "Mi perfil": solo se ve y se edita el perfil de la cuenta autenticada. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PerfilArrendadorIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired CuentaUsuarioRepository cuentas;
    @Autowired ArrendadorRepository arrendadores;

    Long cuentaAdmin, cuentaUsuario;
    String nombresUsuarioOriginal, apellidosUsuarioOriginal, bioUsuarioOriginal;

    @BeforeEach
    void datos() {
        cuentaAdmin = cuentas.findByCorreo("admin@system.com").orElseThrow().getId();
        cuentaUsuario = cuentas.findByCorreo("user@system.com").orElseThrow().getId();
        Arrendador u = perfil(cuentaUsuario);
        nombresUsuarioOriginal = u.getNombres();
        apellidosUsuarioOriginal = u.getApellidos();
        bioUsuarioOriginal = u.getBiografia();
    }

    private RequestPostProcessor como(String correo) {
        return user(new CuentaUsuarioDetails(cuentas.findByCorreo(correo).orElseThrow()));
    }

    private Arrendador perfil(Long cuentaId) {
        em.flush(); em.clear();
        return arrendadores.findByCuentaUsuarioId(cuentaId).orElseThrow();
    }

    private MockHttpServletRequestBuilder parcial(String... pares) {
        MockHttpServletRequestBuilder r = post("/arrendador/perfil").with(csrf());
        for (int i = 0; i < pares.length; i += 2) r.param(pares[i], pares[i + 1]);
        return r;
    }

    // ------------------------------------------------------------------ acceso

    @Test
    void visitanteEsLlevadoAlLogin_enGetYPost() throws Exception {
        mvc.perform(get("/arrendador/perfil")).andExpect(redirectedUrl("/login"));
        mvc.perform(parcial("nombres", "Hackeado")).andExpect(status().is3xxRedirection());
        assertNotEquals("Hackeado", perfil(cuentaAdmin).getNombres());
    }

    @Test
    void postSinCsrfSeRechaza() throws Exception {
        mvc.perform(post("/arrendador/perfil").param("nombres", "X").with(como("admin@system.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadaUsuarioVeSoloSuPerfil() throws Exception {
        String html = mvc.perform(get("/arrendador/perfil").with(como("admin@system.com")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains(perfil(cuentaAdmin).getNumeroDocumento()));
        assertFalse(html.contains(perfil(cuentaUsuario).getNumeroDocumento()));
        assertTrue(html.contains("admin@system.com"));
        assertFalse(html.contains("user@system.com"));
    }

    // ------------------------------------------------------------------ edición propia

    @Test
    void editaSusPropiosDatos() throws Exception {
        mvc.perform(parcial("nombres", "  Ana ", "apellidos", "Gómez", "biografia", "Hola",
                        "urlFotoPerfil", "https://ejemplo.com/f.png")
                        .with(como("admin@system.com")))
                .andExpect(redirectedUrl("/arrendador/perfil?actualizado=true"));

        Arrendador a = perfil(cuentaAdmin);
        assertEquals("Ana", a.getNombres());
        assertEquals("Gómez", a.getApellidos());
        assertEquals("Hola", a.getBiografia());
        assertEquals("https://ejemplo.com/f.png", a.getUrlFotoPerfil());
    }

    @Test
    void patch_enviarSoloUnCampoNoTocaLosDemas() throws Exception {
        Arrendador antes = perfil(cuentaAdmin);
        String nombres = antes.getNombres(), apellidos = antes.getApellidos(), doc = antes.getNumeroDocumento();

        mvc.perform(parcial("biografia", "Solo cambia esto").with(como("admin@system.com")))
                .andExpect(redirectedUrl("/arrendador/perfil?actualizado=true"));

        Arrendador a = perfil(cuentaAdmin);
        assertEquals("Solo cambia esto", a.getBiografia());
        assertEquals(nombres, a.getNombres());
        assertEquals(apellidos, a.getApellidos());
        assertEquals(doc, a.getNumeroDocumento());
    }

    @Test
    void reenviarLosMismosValoresEsValido() throws Exception {
        Arrendador a = perfil(cuentaAdmin);
        mvc.perform(parcial("nombres", a.getNombres(), "apellidos", a.getApellidos(),
                        "numeroDocumento", a.getNumeroDocumento(),
                        "tipoDocumentoId", String.valueOf(a.getTipoDocumento().getId()))
                        .with(como("admin@system.com")))
                .andExpect(redirectedUrl("/arrendador/perfil?actualizado=true"));
    }

    // ------------------------------------------------------------------ nadie edita a otros

    @Test
    void ningunParametroPermiteApuntarAOtroPerfil() throws Exception {
        // intentos de colar el id de otra cuenta/arrendador: se ignoran, solo cambia el propio
        Long idArrendadorUsuario = perfil(cuentaUsuario).getId();
        mvc.perform(parcial("nombres", "Atacante", "id", String.valueOf(idArrendadorUsuario),
                        "arrendadorId", String.valueOf(idArrendadorUsuario),
                        "cuentaUsuarioId", String.valueOf(cuentaUsuario))
                        .with(como("admin@system.com")))
                .andExpect(redirectedUrl("/arrendador/perfil?actualizado=true"));

        assertEquals("Atacante", perfil(cuentaAdmin).getNombres());
        Arrendador victima = perfil(cuentaUsuario);
        assertEquals(nombresUsuarioOriginal, victima.getNombres());
        assertEquals(apellidosUsuarioOriginal, victima.getApellidos());
        assertEquals(bioUsuarioOriginal, victima.getBiografia());
    }

    @Test
    void noExisteRutaConIdParaEditarPerfilesAjenos() throws Exception {
        Long idAjeno = perfil(cuentaUsuario).getId();
        mvc.perform(post("/arrendador/perfil/" + idAjeno).param("nombres", "X").with(csrf())
                .with(como("admin@system.com"))).andExpect(status().is4xxClientError());
        mvc.perform(get("/arrendador/perfil/" + idAjeno).with(como("admin@system.com")))
                .andExpect(status().is4xxClientError());
        assertEquals(nombresUsuarioOriginal, perfil(cuentaUsuario).getNombres());
    }

    // ------------------------------------------------------------------ validación

    @Test
    void datosInvalidosSeRechazanYNoSeGuardan() throws Exception {
        Arrendador antes = perfil(cuentaAdmin);
        String nombres = antes.getNombres();

        String html = mvc.perform(parcial("nombres", "", "numeroDocumento", "12",
                        "urlFotoPerfil", "javascript:alert(1)",
                        "tipoDocumentoId", "99999", "biografia", "x".repeat(1001))
                        .with(como("admin@system.com")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("Ingresa tu nombre"));
        assertTrue(html.contains("número de documento"));
        assertTrue(html.contains("URL http(s)"));
        assertTrue(html.contains("tipo de documento válido"));
        assertTrue(html.contains("biografía"));
        assertEquals(nombres, perfil(cuentaAdmin).getNombres());
    }


    // ------------------------------------------------------------------ medios de contacto

    @Autowired com.aibnb.backend.infrastructure.persistence.repository.ContactoArrendadorRepository contactos;
    @Autowired com.aibnb.backend.infrastructure.persistence.repository.TipoContactoRepository tiposContacto;
    @Autowired com.aibnb.backend.application.service.ArrendadorService arrendadorService;

    /** Los usuarios sembrados no tienen contactos: cada test crea los que necesita. */
    private void contactoInicial(Long cuentaId, String codigo, String valor) {
        arrendadorService.agregarContactoPropio(cuentaId,
                new com.aibnb.backend.application.dto.arrendador.ContactoArrendadorCrearDto(tipo(codigo), valor, true));
    }

    private Long tipo(String codigo) {
        return tiposContacto.findByCodigo(codigo).orElseThrow().getId();
    }

    private MockHttpServletRequestBuilder contacto(String ruta, String... pares) {
        MockHttpServletRequestBuilder r = post("/arrendador/perfil/contactos" + ruta).with(csrf());
        for (int i = 0; i < pares.length; i += 2) r.param(pares[i], pares[i + 1]);
        return r;
    }

    private java.util.List<com.aibnb.backend.infrastructure.persistence.entity.ContactoArrendador> de(Long cuentaId) {
        em.flush(); em.clear();
        return contactos.findByArrendadorId(perfil(cuentaId).getId());
    }

    @Test
    void agregaVariosContactos_yElPrincipalEsUnico() throws Exception {
        mvc.perform(contacto("", "tipoContactoId", String.valueOf(tipo("WHATSAPP")), "valor", "3001112233")
                .with(como("admin@system.com"))).andExpect(redirectedUrl("/arrendador/perfil?contactoGuardado=true#contactos"));
        mvc.perform(contacto("", "tipoContactoId", String.valueOf(tipo("CORREO")), "valor", "yo@ejemplo.com",
                "esPrincipal", "true").with(como("admin@system.com"))).andExpect(status().is3xxRedirection());

        var lista = de(cuentaAdmin);
        assertTrue(lista.size() >= 2);
        assertEquals(1, lista.stream().filter(c -> c.isEsPrincipal()).count(), "exactamente un principal");
        assertEquals("yo@ejemplo.com", lista.stream().filter(c -> c.isEsPrincipal()).findFirst().orElseThrow().getValor());
    }

    @Test
    void actualizaYHacePrincipalYElimina_promoviendoOtroSiSeQuitaElPrincipal() throws Exception {
        contactoInicial(cuentaAdmin, "TELEFONO", "3101234567");
        mvc.perform(contacto("", "tipoContactoId", String.valueOf(tipo("WHATSAPP")), "valor", "3001112233")
                .with(como("admin@system.com")));
        var propios = de(cuentaAdmin);
        var principal = propios.stream().filter(c -> c.isEsPrincipal()).findFirst().orElseThrow();
        var otro = propios.stream().filter(c -> !c.isEsPrincipal()).findFirst().orElseThrow();

        // PATCH: solo el valor
        mvc.perform(contacto("/" + otro.getId() + "/actualizar", "valor", "3009998877").with(como("admin@system.com")))
                .andExpect(status().is3xxRedirection());
        var tras = de(cuentaAdmin).stream().filter(c -> c.getId().equals(otro.getId())).findFirst().orElseThrow();
        assertEquals("3009998877", tras.getValor());
        assertEquals(otro.getTipoContacto().getId(), tras.getTipoContacto().getId());

        // quitar el principal promueve al otro
        mvc.perform(contacto("/" + principal.getId() + "/eliminar").with(como("admin@system.com")))
                .andExpect(status().is3xxRedirection());
        var quedan = de(cuentaAdmin);
        assertTrue(quedan.stream().noneMatch(c -> c.getId().equals(principal.getId())));
        assertEquals(1, quedan.stream().filter(c -> c.isEsPrincipal()).count());
    }

    @Test
    void nadiePuedeModificarNiBorrarLosContactosDeOtro() throws Exception {
        contactoInicial(cuentaUsuario, "TELEFONO", "3201234567");
        var ajeno = de(cuentaUsuario).get(0);
        String valor = ajeno.getValor();
        long total = de(cuentaUsuario).size();

        // el atacante (admin) usa el id del contacto de user en todas las rutas
        mvc.perform(contacto("/" + ajeno.getId() + "/actualizar", "valor", "3000000000", "esPrincipal", "true")
                .with(como("admin@system.com"))).andExpect(status().isOk());
        mvc.perform(contacto("/" + ajeno.getId() + "/eliminar").with(como("admin@system.com")))
                .andExpect(status().isOk());

        var despues = de(cuentaUsuario);
        assertEquals(total, despues.size(), "no se borró nada");
        assertEquals(valor, despues.stream().filter(c -> c.getId().equals(ajeno.getId())).findFirst().orElseThrow().getValor());
    }

    @Test
    void contactoNuevoSeValidaSegunSuTipo_yVisitanteNoPuede() throws Exception {
        long antes = de(cuentaAdmin).size();
        mvc.perform(contacto("", "tipoContactoId", String.valueOf(tipo("CORREO")), "valor", "no-es-correo")
                .with(como("admin@system.com"))).andExpect(status().isOk());
        mvc.perform(contacto("", "tipoContactoId", String.valueOf(tipo("TELEFONO")), "valor", "abc")
                .with(como("admin@system.com"))).andExpect(status().isOk());
        mvc.perform(contacto("", "tipoContactoId", "99999", "valor", "3001112233")
                .with(como("admin@system.com"))).andExpect(status().isOk());
        mvc.perform(contacto("", "tipoContactoId", String.valueOf(tipo("TELEFONO")), "valor", "3001112233"))
                .andExpect(status().is3xxRedirection());
        assertEquals(antes, de(cuentaAdmin).size());
    }

    @Test
    void elPerfilMuestraSusContactosYNoLosAjenos() throws Exception {
        contactoInicial(cuentaAdmin, "TELEFONO", "3101234567");
        contactoInicial(cuentaUsuario, "CORREO", "ajeno@ejemplo.com");
        String valorAjeno = de(cuentaUsuario).get(0).getValor();
        String valorPropio = de(cuentaAdmin).get(0).getValor();
        String html = mvc.perform(get("/arrendador/perfil").with(como("admin@system.com")))
                .andReturn().getResponse().getContentAsString();
        assertTrue(html.contains(valorPropio));
        if (!valorAjeno.equals(valorPropio)) assertFalse(html.contains(valorAjeno));
    }

    @Test
    void elNavegadorNoPuedeInyectarHtmlEnElPerfil() throws Exception {
        mvc.perform(parcial("biografia", "<script>alert(1)</script>").with(como("admin@system.com")));
        String html = mvc.perform(get("/arrendador/perfil").with(como("admin@system.com")))
                .andReturn().getResponse().getContentAsString();
        assertFalse(html.contains("<script>alert(1)</script>"));
    }

    @Test
    void elHeaderMuestraMiPerfilSoloConSesion() throws Exception {
        assertTrue(mvc.perform(get("/arrendador/perfil").with(como("admin@system.com")))
                .andReturn().getResponse().getContentAsString().contains("href=\"/arrendador/perfil\""));
        assertFalse(mvc.perform(get("/explorar")).andReturn().getResponse().getContentAsString()
                .contains("/arrendador/perfil"));
    }
}
