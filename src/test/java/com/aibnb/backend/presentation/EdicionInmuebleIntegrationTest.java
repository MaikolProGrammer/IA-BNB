package com.aibnb.backend.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleCrearDto;
import com.aibnb.backend.application.service.InmuebleService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.ComodidadRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.ImagenInmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.MunicipioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoInmuebleRepository;
import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/**
 * Edición de inmuebles. admin@system.com es dueño del apartamento y user@system.com de la cabaña:
 * cada uno solo puede editar el suyo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EdicionInmuebleIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired CuentaUsuarioRepository cuentas;
    @Autowired InmuebleRepository inmuebles;
    @Autowired PublicacionRepository publicaciones;
    @Autowired ImagenInmuebleRepository imagenes;
    @Autowired InmuebleService inmuebleService;
    @Autowired TipoInmuebleRepository tipos;
    @Autowired MunicipioRepository municipios;
    @Autowired ComodidadRepository comodidades;

    Inmueble delAdmin;     // apartamento de admin@system.com
    Inmueble delUsuario;   // cabaña de user@system.com
    Long cuentaAdmin;
    Long cuentaUsuario;

    @BeforeEach
    void datos() {
        delAdmin = inmuebleDe("admin@system.com");
        delUsuario = inmuebleDe("user@system.com");
        cuentaAdmin = cuentas.findByCorreo("admin@system.com").orElseThrow().getId();
        cuentaUsuario = cuentas.findByCorreo("user@system.com").orElseThrow().getId();
        // los tests de imágenes parten de un inmueble sin imágenes, sin depender de las que siembre el seeder
        imagenes.deleteAll(imagenes.findByInmuebleIdOrderByPosicionAsc(delAdmin.getId()));
        imagenes.deleteAll(imagenes.findByInmuebleIdOrderByPosicionAsc(delUsuario.getId()));
        em.flush();
        em.clear();
    }

    // ---------------------------------------------------------------- el dueño edita

    @Test
    void duenio_veLaPantallaDeEdicionConTodosSusDatos() throws Exception {
        String html = mvc.perform(get("/inmuebles/" + delAdmin.getId() + "/editar").with(comoAdmin()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("Apartamento Moderno Zona Norte"), "título del anuncio");
        assertTrue(html.contains("Estudio equipado cerca a centros comerciales"), "descripción del anuncio");
        assertTrue(html.contains("85500"), "precio");
        assertTrue(html.contains(delAdmin.getDireccion()), "dirección");
        assertTrue(html.contains("name=\"estadoPublicacion\""), "estado del anuncio editable");
        assertTrue(html.contains("name=\"_csrf\""), "el formulario lleva token CSRF");
    }

    @Test
    void duenio_editaElInmuebleLasComodidadesYElAnuncio() throws Exception {
        Long wifi = comodidades.findByCodigo("WIFI").orElseThrow().getId();
        Long piscina = comodidades.findByCodigo("PISCINA").orElseThrow().getId();
        Long casa = tipos.findByCodigo("CASA").orElseThrow().getId();
        Long medellin = municipios.findByCodigoDane("05001").orElseThrow().getId();

        mvc.perform(editar(delAdmin.getId(),
                        "tipoInmuebleId", String.valueOf(casa),
                        "municipioId", String.valueOf(medellin),
                        "direccion", "Carrera 70 # 10-20",
                        "latitud", "6.244203", "longitud", "-75.581211",
                        "maxHuespedes", "6", "habitaciones", "3", "camas", "4", "banos", "2", "areaM2", "95.5",
                        "tituloPublicacion", "Casa renovada en Medellín",
                        "descripcionPublicacion", "Nueva descripción",
                        "precioPorNoche", "250000", "moneda", "USD",
                        "estadoPublicacion", "PAUSADA")
                        .param("comodidadIds", String.valueOf(wifi), String.valueOf(piscina))
                        .with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));

        em.flush();
        em.clear();
        Inmueble i = inmuebles.findById(delAdmin.getId()).orElseThrow();
        assertEquals("CASA", i.getTipoInmueble().getCodigo());
        assertEquals("05001", i.getMunicipio().getCodigoDane());
        assertEquals("Carrera 70 # 10-20", i.getDireccion());
        assertEquals(0, new BigDecimal("6.244203").compareTo(i.getLatitud()));
        assertEquals(6, i.getMaxHuespedes());
        assertEquals(3, i.getHabitaciones());
        assertEquals(4, i.getCamas());
        assertEquals(2, i.getBanos());
        assertEquals(0, new BigDecimal("95.5").compareTo(i.getAreaM2()));
        assertEquals(Set.of("WIFI", "PISCINA"), i.getComodidades().stream()
                .map(c -> c.getComodidad().getCodigo()).collect(java.util.stream.Collectors.toSet()));

        Publicacion p = publicaciones.findByInmuebleId(delAdmin.getId()).get(0);
        assertEquals("Casa renovada en Medellín", p.getTitulo());
        assertEquals("Nueva descripción", p.getDescripcion());
        assertEquals(0, new BigDecimal("250000").compareTo(p.getPrecioPorNoche()));
        assertEquals("USD", p.getMoneda());
        assertEquals(EstadoPublicacion.PAUSADA, p.getEstado());
    }

    @Test
    void duenio_puedeCrearElAnuncioSiElInmuebleNoTeniaUno() throws Exception {
        Inmueble sinAnuncio = crearInmuebleSinAnuncio(cuentaAdmin);

        mvc.perform(editar(sinAnuncio.getId(),
                        "tituloPublicacion", "Anuncio nuevo",
                        "descripcionPublicacion", "Descripción",
                        "precioPorNoche", "90000")
                        .param("publicar", "true")
                        .with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + sinAnuncio.getId() + "/editar?actualizado=true"));

        em.flush();
        em.clear();
        Publicacion p = publicaciones.findByInmuebleId(sinAnuncio.getId()).get(0);
        assertEquals("Anuncio nuevo", p.getTitulo());
        assertEquals(EstadoPublicacion.PUBLICADA, p.getEstado());
    }

    // ---------------------------------------------------------------- imágenes

    @Test
    void duenio_agregaImagenComoPortadaYLaAnteriorDejaDeSerlo() throws Exception {
        ImagenInmueble primera = imagen(delAdmin, "https://ejemplo.com/1.jpg", 1, true);

        mvc.perform(editar(delAdmin.getId()).with(comoAdmin())
                        .param("nuevaUrlImagen", "https://ejemplo.com/2.jpg")
                        .param("nuevaImagenPortada", "true"))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));

        em.flush();
        em.clear();
        List<ImagenInmueble> lista = imagenes.findByInmuebleIdOrderByPosicionAsc(delAdmin.getId());
        assertEquals(2, lista.size());
        assertEquals(1, lista.stream().filter(ImagenInmueble::isEsPortada).count(), "una sola portada");
        assertFalse(imagenes.findById(primera.getId()).orElseThrow().isEsPortada());
        assertEquals("https://ejemplo.com/2.jpg", lista.stream().filter(ImagenInmueble::isEsPortada)
                .findFirst().orElseThrow().getUrl());
    }

    @Test
    void duenio_cambiaLaPortadaYQuitaImagenes() throws Exception {
        ImagenInmueble a = imagen(delAdmin, "https://ejemplo.com/a.jpg", 1, true);
        ImagenInmueble b = imagen(delAdmin, "https://ejemplo.com/b.jpg", 2, false);

        mvc.perform(post("/inmuebles/" + delAdmin.getId() + "/imagenes/" + b.getId() + "/portada")
                        .with(comoAdmin()).with(csrf()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar"));
        em.flush(); em.clear();
        assertTrue(imagenes.findById(b.getId()).orElseThrow().isEsPortada());
        assertFalse(imagenes.findById(a.getId()).orElseThrow().isEsPortada());

        // al quitar la portada, la que queda pasa a serlo
        mvc.perform(post("/inmuebles/" + delAdmin.getId() + "/imagenes/" + b.getId() + "/eliminar")
                        .with(comoAdmin()).with(csrf()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar"));
        em.flush(); em.clear();
        assertFalse(imagenes.existsById(b.getId()));
        assertTrue(imagenes.findById(a.getId()).orElseThrow().isEsPortada());
    }

    // ---------------------------------------------------------------- validación

    @Test
    void datosInvalidos_noCambianNadaYSeMuestranLosErrores() throws Exception {
        String direccionOriginal = delAdmin.getDireccion();

        String html = mvc.perform(editar(delAdmin.getId(),
                        "direccion", "Calle nueva",
                        "latitud", "200",            // fuera de rango
                        "precioPorNoche", "-5")      // negativo
                        .param("nuevaUrlImagen", "javascript:alert(1)")
                        .with(comoAdmin()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("La latitud debe estar entre -90 y 90"));
        assertTrue(html.contains("El precio por noche debe ser mayor que cero"));
        assertTrue(html.contains("La URL de imagen debe empezar por http"));

        em.flush(); em.clear();
        assertEquals(direccionOriginal, inmuebles.findById(delAdmin.getId()).orElseThrow().getDireccion());
        assertEquals(0, imagenes.findByInmuebleIdOrderByPosicionAsc(delAdmin.getId()).size());
        assertEquals(0, new BigDecimal("85500").compareTo(
                publicaciones.findByInmuebleId(delAdmin.getId()).get(0).getPrecioPorNoche()));
    }

    @Test
    void noSePuedeEligirEstadoEliminadoDesdeElFormulario() throws Exception {
        mvc.perform(editar(delAdmin.getId(), "estadoPublicacion", "ELIMINADO").with(comoAdmin()))
                .andExpect(status().isOk());
        em.flush(); em.clear();
        assertEquals(EstadoPublicacion.PUBLICADA, publicaciones.findByInmuebleId(delAdmin.getId()).get(0).getEstado());
    }

    // ---------------------------------------------------------------- AUTORIZACIÓN

    @Test
    void otroArrendador_noPuedeVerLaPantallaDeEdicion() throws Exception {
        mvc.perform(get("/inmuebles/" + delAdmin.getId() + "/editar").with(comoUsuario()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));
    }

    @Test
    void otroArrendador_noPuedeModificarElInmuebleNiElAnuncio() throws Exception {
        String direccion = delAdmin.getDireccion();
        Publicacion antes = publicaciones.findByInmuebleId(delAdmin.getId()).get(0);
        String tituloAntes = antes.getTitulo();

        mvc.perform(editar(delAdmin.getId(),
                        "direccion", "HACKEADO", "tituloPublicacion", "HACKEADO", "precioPorNoche", "1")
                        .with(comoUsuario()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));

        em.flush(); em.clear();
        assertEquals(direccion, inmuebles.findById(delAdmin.getId()).orElseThrow().getDireccion());
        assertEquals(tituloAntes, publicaciones.findById(antes.getId()).orElseThrow().getTitulo());
    }

    @Test
    void otroArrendador_noPuedeTocarLasImagenesAjenas() throws Exception {
        ImagenInmueble ajena = imagen(delAdmin, "https://ejemplo.com/ajena.jpg", 1, true);

        mvc.perform(post("/inmuebles/" + delAdmin.getId() + "/imagenes/" + ajena.getId() + "/eliminar")
                        .with(comoUsuario()).with(csrf()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));
        mvc.perform(post("/inmuebles/" + delAdmin.getId() + "/imagenes/" + ajena.getId() + "/portada")
                        .with(comoUsuario()).with(csrf()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));

        em.flush(); em.clear();
        assertTrue(imagenes.existsById(ajena.getId()), "la imagen ajena sigue existiendo");
    }

    @Test
    void otroArrendador_noPuedeUsarSuPropioInmuebleParaTocarUnaImagenAjena() throws Exception {
        // ruta de SU inmueble pero con el id de una imagen del inmueble de otro
        ImagenInmueble ajena = imagen(delAdmin, "https://ejemplo.com/ajena.jpg", 1, true);

        mvc.perform(post("/inmuebles/" + delUsuario.getId() + "/imagenes/" + ajena.getId() + "/eliminar")
                        .with(comoUsuario()).with(csrf()));
        mvc.perform(post("/inmuebles/" + delUsuario.getId() + "/imagenes/" + ajena.getId() + "/portada")
                        .with(comoUsuario()).with(csrf()));

        em.flush(); em.clear();
        assertTrue(imagenes.existsById(ajena.getId()));
        assertTrue(imagenes.findById(ajena.getId()).orElseThrow().isEsPortada());
    }

    @Test
    void noSePuedeColarElIdDeLaPublicacionDeOtroEnElFormulario() throws Exception {
        Publicacion deAdmin = publicaciones.findByInmuebleId(delAdmin.getId()).get(0);
        String tituloAdmin = deAdmin.getTitulo();

        // el usuario edita SU inmueble pero envía publicacionId/inmuebleId ajenos como parámetros extra
        mvc.perform(editar(delUsuario.getId(),
                        "tituloPublicacion", "TITULO DEL USUARIO", "descripcionPublicacion", "d",
                        "precioPorNoche", "100000")
                        .param("publicacionId", String.valueOf(deAdmin.getId()))
                        .param("inmuebleId", String.valueOf(delAdmin.getId()))
                        .with(comoUsuario()))
                .andExpect(redirectedUrl("/inmuebles/" + delUsuario.getId() + "/editar?actualizado=true"));

        em.flush(); em.clear();
        assertEquals(tituloAdmin, publicaciones.findById(deAdmin.getId()).orElseThrow().getTitulo());
        assertEquals("TITULO DEL USUARIO", publicaciones.findByInmuebleId(delUsuario.getId()).get(0).getTitulo());
    }

    @Test
    void inmuebleInexistente_seTrataIgualQueUnoAjeno() throws Exception {
        mvc.perform(get("/inmuebles/999999/editar").with(comoAdmin()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));
        mvc.perform(editar(999999L).with(comoAdmin()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));
    }

    @Test
    void visitante_noPuedeEditarNada() throws Exception {
        mvc.perform(get("/inmuebles/" + delAdmin.getId() + "/editar")).andExpect(redirectedUrl("/login"));
        mvc.perform(editarSinCsrf(delAdmin.getId())).andExpect(status().isForbidden()); // sin CSRF ni sesión
        mvc.perform(editar(delAdmin.getId())).andExpect(redirectedUrl("/login"));
    }

    @Test
    void sinTokenCsrf_laEdicionSeRechaza() throws Exception {
        MockHttpServletRequestBuilder sinCsrf = post("/inmuebles/" + delAdmin.getId() + "/editar")
                .with(comoAdmin()).param("direccion", "x");
        mvc.perform(sinCsrf).andExpect(status().isForbidden());
    }


    // ---------------------------------------------------------------- PATCH (edición parcial)

    @Test
    void patch_reenviarElMismoPrecioEsValido() throws Exception {
        // el precio sembrado (85500) no es múltiplo de 1000: antes el navegador lo rechazaba
        mvc.perform(parcial(delAdmin.getId(), "precioPorNoche", "85500").with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));

        em.flush(); em.clear();
        assertEquals(0, new BigDecimal("85500").compareTo(
                publicaciones.findByInmuebleId(delAdmin.getId()).get(0).getPrecioPorNoche()));
    }

    @Test
    void patch_enviarSoloElPrecioNoTocaNingunOtroCampo() throws Exception {
        Inmueble antes = inmuebles.findById(delAdmin.getId()).orElseThrow();
        String direccion = antes.getDireccion();
        int huespedes = antes.getMaxHuespedes();
        Set<String> comodidadesAntes = codigosComodidades(antes);
        Publicacion pub = publicaciones.findByInmuebleId(delAdmin.getId()).get(0);
        String titulo = pub.getTitulo(), descripcion = pub.getDescripcion();

        mvc.perform(parcial(delAdmin.getId(), "precioPorNoche", "12345.67").with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));

        em.flush(); em.clear();
        Inmueble i = inmuebles.findById(delAdmin.getId()).orElseThrow();
        assertEquals(direccion, i.getDireccion());
        assertEquals(huespedes, i.getMaxHuespedes());
        assertEquals(comodidadesAntes, codigosComodidades(i), "las comodidades no se tocan si no se envían");
        Publicacion p = publicaciones.findByInmuebleId(delAdmin.getId()).get(0);
        assertEquals(0, new BigDecimal("12345.67").compareTo(p.getPrecioPorNoche()));
        assertEquals(titulo, p.getTitulo());
        assertEquals(descripcion, p.getDescripcion());
        assertEquals(EstadoPublicacion.PUBLICADA, p.getEstado());
    }

    @Test
    void patch_enviarSoloElEstadoOSoloElTitulo() throws Exception {
        mvc.perform(parcial(delAdmin.getId(), "estadoPublicacion", "PAUSADA").with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));
        mvc.perform(parcial(delAdmin.getId(), "tituloPublicacion", "Solo cambia el título").with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));

        em.flush(); em.clear();
        Publicacion p = publicaciones.findByInmuebleId(delAdmin.getId()).get(0);
        assertEquals("Solo cambia el título", p.getTitulo());
        assertEquals(EstadoPublicacion.PAUSADA, p.getEstado());
        assertEquals(0, new BigDecimal("85500").compareTo(p.getPrecioPorNoche()));
    }

    @Test
    void patch_enviarSoloUnCampoDelInmueble() throws Exception {
        mvc.perform(parcial(delAdmin.getId(), "habitaciones", "5").with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));

        em.flush(); em.clear();
        Inmueble i = inmuebles.findById(delAdmin.getId()).orElseThrow();
        assertEquals(5, i.getHabitaciones());
        assertEquals("Bogotá, Colombia", i.getDireccion());
        assertEquals(2, i.getMaxHuespedes());
    }

    @Test
    void patch_comodidades_sinMarcadorNoSeTocan_conMarcadorSinIdsSeQuitanTodas_conIdsSeReemplazan() throws Exception {
        Set<String> originales = codigosComodidades(inmuebles.findById(delAdmin.getId()).orElseThrow());
        assertFalse(originales.isEmpty());

        mvc.perform(parcial(delAdmin.getId(), "direccion", "Otra dirección").with(comoAdmin()));
        em.flush(); em.clear();
        assertEquals(originales, codigosComodidades(inmuebles.findById(delAdmin.getId()).orElseThrow()));

        Long piscina = comodidades.findByCodigo("PISCINA").orElseThrow().getId();
        mvc.perform(parcial(delAdmin.getId(), "_comodidades", "1").param("comodidadIds", String.valueOf(piscina))
                .with(comoAdmin()));
        em.flush(); em.clear();
        assertEquals(Set.of("PISCINA"), codigosComodidades(inmuebles.findById(delAdmin.getId()).orElseThrow()));

        mvc.perform(parcial(delAdmin.getId(), "_comodidades", "1").with(comoAdmin())); // ninguna marcada
        em.flush(); em.clear();
        assertTrue(codigosComodidades(inmuebles.findById(delAdmin.getId()).orElseThrow()).isEmpty());
    }

    @Test
    void patch_reenviarElFormularioCompletoSinCambiosEsValido() throws Exception {
        String direccion = delAdmin.getDireccion();
        mvc.perform(editar(delAdmin.getId()).with(comoAdmin()))
                .andExpect(redirectedUrl("/inmuebles/" + delAdmin.getId() + "/editar?actualizado=true"));
        em.flush(); em.clear();
        assertEquals(direccion, inmuebles.findById(delAdmin.getId()).orElseThrow().getDireccion());
    }

    @Test
    void patch_unValorEnviadoPeroVacioSiSeValida() throws Exception {
        // ausente = no se toca; presente y vacío = error (no se borra la dirección en silencio)
        String html = mvc.perform(parcial(delAdmin.getId(), "direccion", "").with(comoAdmin()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("La dirección es obligatoria"));
        em.flush(); em.clear();
        assertEquals("Bogotá, Colombia", inmuebles.findById(delAdmin.getId()).orElseThrow().getDireccion());
    }

    @Test
    void patch_otroArrendadorNoPuedeEditarParcialmenteElInmuebleAjeno() throws Exception {
        mvc.perform(parcial(delAdmin.getId(), "precioPorNoche", "1").with(comoUsuario()))
                .andExpect(redirectedUrl("/arrendador/inmuebles?error=no-encontrado"));
        em.flush(); em.clear();
        assertEquals(0, new BigDecimal("85500").compareTo(
                publicaciones.findByInmuebleId(delAdmin.getId()).get(0).getPrecioPorNoche()));
    }

    @Test
    void formulario_loscamposNumericosNoImponenPasosArbitrarios() throws Exception {
        String edicion = mvc.perform(get("/inmuebles/" + delAdmin.getId() + "/editar").with(comoAdmin()))
                .andReturn().getResponse().getContentAsString();
        String creacion = mvc.perform(get("/inmuebles/nuevo").with(comoAdmin()))
                .andReturn().getResponse().getContentAsString();

        for (String html : List.of(edicion, creacion)) {
            assertFalse(html.contains("step=\"1000\""), "el precio no debe forzar múltiplos de 1000");
            assertTrue(html.contains("name=\"precioPorNoche\"") && html.contains("step=\"any\""));
        }
    }

    // ---------------------------------------------------------------- panel

    @Test
    void panel_enlazaALaEdicionDeSusInmueblesYALaCreacion() throws Exception {
        String html = mvc.perform(get("/arrendador/inmuebles").with(comoAdmin()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("href=\"/inmuebles/" + delAdmin.getId() + "/editar\""));
        assertFalse(html.contains("href=\"/inmuebles/" + delUsuario.getId() + "/editar\""),
                "no ofrece editar inmuebles de otros");
        assertTrue(html.contains("href=\"/inmuebles/nuevo\""));
    }

    @Test
    void creacion_tambienValidaLasUrlsDeImagen() throws Exception {
        long antes = inmuebles.count();
        mvc.perform(post("/inmuebles/nuevo").with(comoAdmin()).with(csrf())
                        .param("tipoInmuebleId", String.valueOf(tipos.findByCodigo("CASA").orElseThrow().getId()))
                        .param("municipioId", String.valueOf(municipios.findByCodigoDane("11001").orElseThrow().getId()))
                        .param("direccion", "Calle 1").param("latitud", "4.6").param("longitud", "-74.0")
                        .param("maxHuespedes", "2").param("habitaciones", "1").param("camas", "1")
                        .param("banos", "1").param("areaM2", "30")
                        .param("urlsImagenes", "data:text/html;base64,AAAA"))
                .andExpect(status().isOk());
        assertEquals(antes, inmuebles.count());
    }

    // ---------------------------------------------------------------- utilidades

    /**
     * Petición de edición con datos válidos por defecto. {@code cambios} son pares clave/valor que REEMPLAZAN
     * los de por defecto (MockMvc.param() agrega valores y el servidor tomaría el primero).
     */
    private MockHttpServletRequestBuilder editar(Long inmuebleId, String... cambios) {
        return construirEdicion(inmuebleId, cambios).with(csrf());
    }

    /** Edición parcial: solo viajan los pares indicados (más el token CSRF). */
    private MockHttpServletRequestBuilder parcial(Long inmuebleId, String... pares) {
        MockHttpServletRequestBuilder req = post("/inmuebles/" + inmuebleId + "/editar").with(csrf());
        for (int k = 0; k < pares.length; k += 2) {
            req.param(pares[k], pares[k + 1]);
        }
        return req;
    }

    private static Set<String> codigosComodidades(Inmueble i) {
        return i.getComodidades().stream().map(c -> c.getComodidad().getCodigo())
                .collect(java.util.stream.Collectors.toSet());
    }

    private MockHttpServletRequestBuilder editarSinCsrf(Long inmuebleId) {
        return construirEdicion(inmuebleId);
    }

    private MockHttpServletRequestBuilder construirEdicion(Long inmuebleId, String... cambios) {
        java.util.Map<String, String> datos = new java.util.LinkedHashMap<>();
        datos.put("tipoInmuebleId", String.valueOf(tipos.findByCodigo("APARTAMENTO").orElseThrow().getId()));
        datos.put("municipioId", String.valueOf(municipios.findByCodigoDane("11001").orElseThrow().getId()));
        datos.put("direccion", "Bogotá, Colombia");
        datos.put("latitud", "4.7110");
        datos.put("longitud", "-74.0721");
        datos.put("maxHuespedes", "2");
        datos.put("habitaciones", "1");
        datos.put("camas", "1");
        datos.put("banos", "1");
        datos.put("areaM2", "45");
        datos.put("tituloPublicacion", "Apartamento Moderno Zona Norte");
        datos.put("descripcionPublicacion", "Estudio equipado cerca a centros comerciales.");
        datos.put("precioPorNoche", "85500");
        datos.put("moneda", "COP");
        datos.put("estadoPublicacion", "PUBLICADA");
        for (int k = 0; k < cambios.length; k += 2) {
            datos.put(cambios[k], cambios[k + 1]);
        }
        MockHttpServletRequestBuilder req = post("/inmuebles/" + inmuebleId + "/editar");
        datos.forEach(req::param);
        return req;
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor comoAdmin() {
        return user(new CuentaUsuarioDetails(cuentas.findByCorreo("admin@system.com").orElseThrow()));
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor comoUsuario() {
        return user(new CuentaUsuarioDetails(cuentas.findByCorreo("user@system.com").orElseThrow()));
    }

    private Inmueble inmuebleDe(String correo) {
        return inmuebles.findAll().stream()
                .filter(i -> correo.equals(i.getArrendador().getCuentaUsuario().getCorreo()))
                .findFirst().orElseThrow();
    }

    private ImagenInmueble imagen(Inmueble inmueble, String url, int posicion, boolean portada) {
        ImagenInmueble img = new ImagenInmueble();
        img.setInmueble(inmueble);
        img.setUrl(url);
        img.setPosicion(posicion);
        img.setEsPortada(portada);
        ImagenInmueble guardada = imagenes.saveAndFlush(img);
        em.clear();
        return guardada;
    }

    private Inmueble crearInmuebleSinAnuncio(Long cuentaId) {
        var dto = inmuebleService.crear(cuentaId, new InmuebleCrearDto(
                tipos.findByCodigo("CASA").orElseThrow().getId(),
                municipios.findByCodigoDane("11001").orElseThrow().getId(),
                "Calle 9", new BigDecimal("4.6"), new BigDecimal("-74.0"),
                2, 1, 1, 1, new BigDecimal("40"), Set.of(),
                List.of(new ImagenInmuebleCrearDto("https://ejemplo.com/z.jpg", 1, true))));
        em.flush();
        em.clear();
        return inmuebles.findById(dto.id()).orElseThrow();
    }
}
