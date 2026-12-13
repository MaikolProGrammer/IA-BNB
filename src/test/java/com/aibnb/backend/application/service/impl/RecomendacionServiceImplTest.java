package com.aibnb.backend.application.service.impl;

import static com.aibnb.backend.application.matching.PublicacionesDePrueba.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aibnb.backend.application.dto.publicacion.PublicacionResumenDto;
import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.RecomendacionDto;
import com.aibnb.backend.application.dto.recomendacion.ResultadoRecomendacionDto;
import com.aibnb.backend.application.mapper.PublicacionMapper;
import com.aibnb.backend.application.matching.CapacidadCriterio;
import com.aibnb.backend.application.matching.PrecioCriterio;
import com.aibnb.backend.application.matching.UbicacionCriterio;
import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

class RecomendacionServiceImplTest {

    private final PublicacionRepository repositorio = mock(PublicacionRepository.class);
    private final PublicacionMapper mapper = mock(PublicacionMapper.class);
    private final RecomendacionServiceImpl service = new RecomendacionServiceImpl(
            repositorio, mapper, List.of(new PrecioCriterio(), new CapacidadCriterio(), new UbicacionCriterio()));

    private final Municipio muni = municipio(10, departamento(1));

    @BeforeEach
    void mapperDevuelveResumenConElId() {
        when(mapper.toResumenDto(any(Publicacion.class))).thenAnswer(inv -> {
            Publicacion p = inv.getArgument(0);
            return new PublicacionResumenDto(p.getId(), p.getTitulo(), p.getPrecioPorNoche(), "COP", null, null, 0, null, null);
        });
    }

    private static PreferenciasDto presupuesto(String valor) {
        return new PreferenciasDto(new BigDecimal(valor), null, null, null, null, null, null);
    }

    @Test
    void rechazaPreferenciasNulasOVacias() {
        assertThrows(IllegalArgumentException.class, () -> service.recomendar(null, 5));
        assertThrows(IllegalArgumentException.class,
                () -> service.recomendar(new PreferenciasDto(null, null, null, null, null, null, java.util.Set.of()), 5));
    }

    @Test
    void ordenaDeMayorAMenorPuntajeYCalculaElDesglose() {
        Publicacion barata = publicacion(1, "80000", 2, 1, muni, tipo(1));
        Publicacion cara = publicacion(2, "150000", 2, 1, muni, tipo(1));
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of(cara, barata));

        List<RecomendacionDto> resultado = service.recomendar(presupuesto("100000"), 10);

        assertEquals(List.of(1L, 2L), resultado.stream().map(r -> r.publicacion().id()).toList());
        assertEquals(100, resultado.get(0).puntaje());
        assertEquals(50, resultado.get(1).puntaje());
        assertEquals("Precio", resultado.get(0).desglose().get(0).criterio());
    }

    @Test
    void soloPromediaLosCriteriosQueElUsuarioExpreso() {
        // Cumple el presupuesto (peso 3) pero no la capacidad (peso 2, cumple 0.5): (3*1 + 2*0.5) / 5 = 80 %
        Publicacion p = publicacion(1, "90000", 2, 1, muni, tipo(1));
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of(p));

        var pref = new PreferenciasDto(new BigDecimal("100000"), 4, null, null, null, null, null);
        assertEquals(80, service.recomendar(pref, 10).get(0).puntaje());
    }

    @Test
    void conEmpateDesempataPorLaMasReciente() {
        Publicacion vieja = publicacion(1, "50000", 2, 1, muni, tipo(1));
        Publicacion nueva = publicacion(2, "50000", 2, 1, muni, tipo(1));
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of(vieja, nueva));

        List<RecomendacionDto> resultado = service.recomendar(presupuesto("100000"), 10);
        assertEquals(List.of(2L, 1L), resultado.stream().map(r -> r.publicacion().id()).toList());
    }

    @Test
    void buscarCoincidenciasDevuelveSoloLasQueAlcanzanElUmbral() {
        Publicacion cumple = publicacion(1, "80000", 2, 1, muni, tipo(1));
        Publicacion noCumple = publicacion(2, "190000", 2, 1, muni, tipo(1)); // 10 % de cumplimiento
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of(noCumple, cumple));

        ResultadoRecomendacionDto r = service.buscarCoincidencias(presupuesto("100000"), 10);

        assertTrue(r.hayCoincidencias());
        assertNull(r.mensaje());
        assertEquals(List.of(1L), r.recomendaciones().stream().map(x -> x.publicacion().id()).toList());
        assertEquals(RecomendacionServiceImpl.UMBRAL_COINCIDENCIA, r.umbralCoincidencia());
    }

    @Test
    void buscarCoincidenciasAvisaCuandoNingunoCumpleYOfreceLasMasCercanas() {
        // todos exceden el presupuesto: ninguno llega al umbral
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of(
                publicacion(1, "190000", 2, 1, muni, tipo(1)),
                publicacion(2, "150000", 2, 1, muni, tipo(1)),
                publicacion(3, "170000", 2, 1, muni, tipo(1)),
                publicacion(4, "199000", 2, 1, muni, tipo(1))));

        ResultadoRecomendacionDto r = service.buscarCoincidencias(presupuesto("100000"), 10);

        assertFalse(r.hayCoincidencias());
        assertTrue(r.mensaje().contains("No hay suficientes inmuebles que cumplan tus criterios"));
        assertEquals(3, r.recomendaciones().size(), "solo las 3 más cercanas");
        assertEquals(2L, r.recomendaciones().get(0).publicacion().id(), "la más cercana primero");
        assertTrue(r.recomendaciones().stream().allMatch(x -> x.puntaje() < r.umbralCoincidencia()));
    }

    @Test
    void buscarCoincidenciasSinInmueblesPublicadosLoDice() {
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of());

        ResultadoRecomendacionDto r = service.buscarCoincidencias(presupuesto("100000"), 10);

        assertFalse(r.hayCoincidencias());
        assertTrue(r.recomendaciones().isEmpty());
        assertEquals("Todavía no hay inmuebles publicados.", r.mensaje());
    }

    @Test
    void buscarCoincidenciasExigeAlgunaPreferencia() {
        assertThrows(IllegalArgumentException.class, () -> service.buscarCoincidencias(null, 5));
    }

    @Test
    void respetaElLimite() {
        when(repositorio.findAll(any(Specification.class))).thenReturn(List.of(
                publicacion(1, "1", 2, 1, muni, tipo(1)),
                publicacion(2, "1", 2, 1, muni, tipo(1)),
                publicacion(3, "1", 2, 1, muni, tipo(1))));

        assertEquals(2, service.recomendar(presupuesto("100000"), 2).size());
    }
}
