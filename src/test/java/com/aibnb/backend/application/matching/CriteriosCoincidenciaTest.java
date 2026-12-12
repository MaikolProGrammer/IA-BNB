package com.aibnb.backend.application.matching;

import static com.aibnb.backend.application.matching.PublicacionesDePrueba.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.Departamento;
import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CriteriosCoincidenciaTest {

    private static final Departamento DEPTO = departamento(1);
    private static final Municipio MUNI = municipio(10, DEPTO);

    private static PreferenciasDto prefs(BigDecimal presupuesto, Integer huespedes, Integer habitaciones,
                                         Long depto, Long muni, Long tipo, Set<Long> comodidades) {
        return new PreferenciasDto(presupuesto, huespedes, habitaciones, depto, muni, tipo, comodidades);
    }

    private static final PreferenciasDto NADA = prefs(null, null, null, null, null, null, null);

    @Test
    void todosLosCriteriosSeAbstienenSinPreferencias() {
        Publicacion p = publicacion(1, "100000", 4, 2, MUNI, tipo(1));
        for (CriterioCoincidencia c : new CriterioCoincidencia[] {
                new PrecioCriterio(), new CapacidadCriterio(), new UbicacionCriterio(),
                new TipoInmuebleCriterio(), new ComodidadesCriterio()}) {
            assertEquals(Optional.empty(), c.evaluar(p, NADA), c.nombre());
        }
    }

    @Test
    void precioDentroDelPresupuestoCumpleDelTodo() {
        Publicacion p = publicacion(1, "100000", 4, 2, MUNI, tipo(1));
        var pref = prefs(new BigDecimal("100000"), null, null, null, null, null, null);
        assertEquals(Optional.of(1.0), new PrecioCriterio().evaluar(p, pref));
    }

    @Test
    void precioPorEncimaBajaLinealmenteYLlegaACeroAlDuplicar() {
        var criterio = new PrecioCriterio();
        var pref = prefs(new BigDecimal("100000"), null, null, null, null, null, null);
        assertEquals(0.5, criterio.evaluar(publicacion(1, "150000", 4, 2, MUNI, tipo(1)), pref).orElseThrow(), 1e-9);
        assertEquals(0.0, criterio.evaluar(publicacion(2, "250000", 4, 2, MUNI, tipo(1)), pref).orElseThrow(), 1e-9);
    }

    @Test
    void capacidadPromediaHuespedesYHabitaciones() {
        Publicacion p = publicacion(1, "1", 2, 4, MUNI, tipo(1)); // 2 huéspedes, 4 habitaciones
        var pref = prefs(null, 4, 2, null, null, null, null);   // pide 4 y 2 -> 0.5 y 1.0
        assertEquals(0.75, new CapacidadCriterio().evaluar(p, pref).orElseThrow(), 1e-9);
    }

    @Test
    void capacidadConSoloHuespedesIgnoraHabitaciones() {
        Publicacion p = publicacion(1, "1", 6, 1, MUNI, tipo(1));
        var pref = prefs(null, 4, null, null, null, null, null);
        assertEquals(1.0, new CapacidadCriterio().evaluar(p, pref).orElseThrow(), 1e-9);
    }

    @Test
    void ubicacionMismoMunicipioDepartamentoYOtroLugar() {
        var criterio = new UbicacionCriterio();
        Publicacion p = publicacion(1, "1", 1, 1, MUNI, tipo(1));
        Departamento otroDepto = departamento(2);

        assertEquals(1.0, criterio.evaluar(p, prefs(null, null, null, null, 10L, null, null)).orElseThrow());
        assertEquals(0.5, criterio.evaluar(p, prefs(null, null, null, 1L, 99L, null, null)).orElseThrow());
        assertEquals(0.0, criterio.evaluar(p, prefs(null, null, null, 2L, 99L, null, null)).orElseThrow());
        assertEquals(1.0, criterio.evaluar(p, prefs(null, null, null, 1L, null, null, null)).orElseThrow());
        assertEquals(0.0, criterio.evaluar(p, prefs(null, null, null, otroDepto.getId(), null, null, null)).orElseThrow());
    }

    @Test
    void tipoDeInmuebleEsTodoONada() {
        var criterio = new TipoInmuebleCriterio();
        Publicacion p = publicacion(1, "1", 1, 1, MUNI, tipo(7));
        assertEquals(1.0, criterio.evaluar(p, prefs(null, null, null, null, null, 7L, null)).orElseThrow());
        assertEquals(0.0, criterio.evaluar(p, prefs(null, null, null, null, null, 8L, null)).orElseThrow());
    }

    @Test
    void comodidadesCumpleEnProporcion() {
        Publicacion p = publicacion(1, "1", 1, 1, MUNI, tipo(1), comodidad(1), comodidad(2));
        var criterio = new ComodidadesCriterio();
        assertEquals(1.0, criterio.evaluar(p, prefs(null, null, null, null, null, null, Set.of(1L, 2L))).orElseThrow());
        assertEquals(0.5, criterio.evaluar(p, prefs(null, null, null, null, null, null, Set.of(1L, 3L))).orElseThrow());
        assertTrue(criterio.evaluar(p, prefs(null, null, null, null, null, null, Set.of())).isEmpty());
    }
}
