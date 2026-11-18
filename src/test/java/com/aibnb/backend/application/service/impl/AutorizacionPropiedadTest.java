package com.aibnb.backend.application.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;
import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionActualizarDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionCrearDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionRespuestaDto;
import com.aibnb.backend.application.service.AuthService;
import com.aibnb.backend.application.service.InmuebleService;
import com.aibnb.backend.application.service.PublicacionService;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.MunicipioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.RolRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoInmuebleRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Los servicios reciben el id de la CUENTA autenticada. Estas pruebas fuerzan el caso en que el id de
 * cuenta de un usuario coincide con el id de ARRENDADOR de otro (ids que ya no van de la mano) y
 * comprueban que aun así nadie puede tocar lo ajeno.
 */
@SpringBootTest
@Transactional
class AutorizacionPropiedadTest {

    private static final AtomicInteger SECUENCIA = new AtomicInteger();

    @Autowired AuthService authService;
    @Autowired InmuebleService inmuebleService;
    @Autowired PublicacionService publicacionService;
    @Autowired CuentaUsuarioRepository cuentas;
    @Autowired ArrendadorRepository arrendadores;
    @Autowired RolRepository roles;
    @Autowired TipoDocumentoRepository tiposDocumento;
    @Autowired TipoInmuebleRepository tiposInmueble;
    @Autowired MunicipioRepository municipios;

    /** Atacante y víctima tales que atacante.cuentaId == victima.arrendadorId. */
    private record Par(Arrendador atacante, Arrendador victima) {
        Long cuentaAtacante() { return atacante.getCuentaUsuario().getId(); }
        Long cuentaVictima() { return victima.getCuentaUsuario().getId(); }
    }

    private Par prepararIdsDivergentes() {
        Arrendador atacante = registrar();
        if (atacante.getCuentaUsuario().getId().equals(atacante.getId())) {
            // sin divergencia todavía: se consume un id de cuenta sin perfil y se repite
            CuentaUsuario huerfana = new CuentaUsuario();
            huerfana.setRol(roles.findByNombre("ARRENDADOR").orElseThrow());
            huerfana.setCorreo("huerfana" + SECUENCIA.incrementAndGet() + "@test.com");
            huerfana.setHashContrasena("x");
            cuentas.saveAndFlush(huerfana);
            atacante = registrar();
        }
        Long objetivo = atacante.getCuentaUsuario().getId();
        Arrendador victima = null;
        for (int i = 0; i < 50 && (victima == null || !victima.getId().equals(objetivo)); i++) {
            victima = registrar();
        }
        assertEquals(objetivo, victima.getId(), "no se logró el escenario de ids divergentes");
        assertTrue(!victima.getCuentaUsuario().getId().equals(objetivo));
        return new Par(atacante, victima);
    }

    private Arrendador registrar() {
        int n = SECUENCIA.incrementAndGet();
        Long cc = tiposDocumento.findByCodigo("CC").orElseThrow().getId();
        var cuenta = authService.registrarArrendador(new RegistroArrendadorDto(
                "u" + n + "@test.com", "Clave#2026",
                new ArrendadorCrearDto(cc, "9000" + n, "Nombre", "Apellido", null, null, List.of())));
        return arrendadores.findByCuentaUsuarioId(cuenta.id()).orElseThrow();
    }

    private InmuebleRespuestaDto crearInmueble(Long cuentaId) {
        return inmuebleService.crear(cuentaId, new InmuebleCrearDto(
                tiposInmueble.findByCodigo("CASA").orElseThrow().getId(),
                municipios.findByCodigoDane("11001").orElseThrow().getId(),
                "Calle 1 # 2-3", new BigDecimal("4.60"), new BigDecimal("-74.08"),
                4, 2, 2, 1, new BigDecimal("60"), Set.of(),
                List.of(new ImagenInmuebleCrearDto("https://ejemplo.com/a.jpg", 1, true))));
    }

    private PublicacionRespuestaDto crearPublicacion(Long cuentaId, Long inmuebleId) {
        return publicacionService.crear(cuentaId, new PublicacionCrearDto(
                inmuebleId, "Titulo", "Descripcion", new BigDecimal("100000"), "COP"));
    }

    @Test
    void publicacion_noSePuedeEditarConElIdDeCuentaIgualAlIdDeArrendadorAjeno() {
        Par par = prepararIdsDivergentes();
        InmuebleRespuestaDto inmueble = crearInmueble(par.cuentaVictima());
        PublicacionRespuestaDto publicacion = crearPublicacion(par.cuentaVictima(), inmueble.id());

        PublicacionActualizarDto cambio = new PublicacionActualizarDto(
                "HACKEADO", "x", new BigDecimal("1"), "COP", EstadoPublicacion.PUBLICADA);

        assertThrows(RuntimeException.class,
                () -> publicacionService.actualizar(par.cuentaAtacante(), publicacion.id(), cambio));
        assertThrows(RuntimeException.class,
                () -> publicacionService.obtenerPorIdYArrendador(par.cuentaAtacante(), publicacion.id()));
        assertThrows(RuntimeException.class,
                () -> publicacionService.eliminar(par.cuentaAtacante(), publicacion.id()));
        assertEquals("Titulo", publicacionService
                .obtenerPorIdYArrendador(par.cuentaVictima(), publicacion.id()).titulo());
    }

    @Test
    void publicacion_noSePuedeCrearSobreElInmuebleDeOtro() {
        Par par = prepararIdsDivergentes();
        InmuebleRespuestaDto inmueble = crearInmueble(par.cuentaVictima());

        assertThrows(RuntimeException.class, () -> crearPublicacion(par.cuentaAtacante(), inmueble.id()));
    }

    @Test
    void publicacion_listadoDelAtacanteNoIncluyeLasAjenas() {
        Par par = prepararIdsDivergentes();
        InmuebleRespuestaDto inmueble = crearInmueble(par.cuentaVictima());
        crearPublicacion(par.cuentaVictima(), inmueble.id());

        assertEquals(0, publicacionService.listarPorArrendador(par.cuentaAtacante(), PageRequest.of(0, 50))
                .getTotalElements());
        assertEquals(1, publicacionService.listarPorArrendador(par.cuentaVictima(), PageRequest.of(0, 50))
                .getTotalElements());
    }

    @Test
    void inmueble_atacanteNoPuedeVerNiModificarElDeLaVictima() {
        Par par = prepararIdsDivergentes();
        InmuebleRespuestaDto inmueble = crearInmueble(par.cuentaVictima());

        assertThrows(RuntimeException.class, () -> inmuebleService.obtenerPropio(par.cuentaAtacante(), inmueble.id()));
        assertThrows(RuntimeException.class, () -> inmuebleService.eliminar(par.cuentaAtacante(), inmueble.id()));
        assertThrows(RuntimeException.class, () -> inmuebleService.agregarImagen(
                par.cuentaAtacante(), inmueble.id(), new ImagenInmuebleCrearDto("https://x.com/y.jpg", 9, false)));
    }
}
