package com.aibnb.backend.application.geo;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DistanciaGeograficaTest {

    // Bogotá (4.7110, -74.0721) y Medellín (6.2442, -75.5812): ~240 km en línea recta.
    @Test
    void bogotaMedellinEstaAProximadamente240Km() {
        double km = DistanciaGeografica.kilometros(4.7110, -74.0721, 6.2442, -75.5812);
        assertEquals(240, km, 6);
    }

    @Test
    void mismoPuntoEsCero() {
        assertEquals(0.0, DistanciaGeografica.kilometros(4.6097, -74.0817, 4.6097, -74.0817), 1e-9);
    }

    @Test
    void esSimetrica() {
        double ida = DistanciaGeografica.kilometros(4.7110, -74.0721, 6.2442, -75.5812);
        double vuelta = DistanciaGeografica.kilometros(6.2442, -75.5812, 4.7110, -74.0721);
        assertEquals(ida, vuelta, 1e-9);
    }

    @Test
    void unGradoDeLatitudSonCercaDe111Km() {
        assertEquals(111.19, DistanciaGeografica.kilometros(0, 0, 1, 0), 0.05);
    }

    @Test
    void puntosAntipodasNoGeneranNaN() {
        double km = DistanciaGeografica.kilometros(0, 0, 0, 180);
        assertFalse(Double.isNaN(km));
        assertEquals(Math.PI * DistanciaGeografica.RADIO_TIERRA_KM, km, 0.01);
    }

    @Test
    void coordenadaFueraDeRangoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> DistanciaGeografica.kilometros(91, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> DistanciaGeografica.kilometros(0, 0, 0, -181));
    }

    @Test
    void conBigDecimalDevuelveNullSiFaltaUnaCoordenada() {
        assertNull(DistanciaGeografica.kilometros(null, new BigDecimal("-74.0"), new BigDecimal("4.0"),
                new BigDecimal("-74.0")));
    }

    @Test
    void conBigDecimalCalculaIgualQueConDouble() {
        Double km = DistanciaGeografica.kilometros(new BigDecimal("4.7110"), new BigDecimal("-74.0721"),
                new BigDecimal("6.2442"), new BigDecimal("-75.5812"));
        assertEquals(DistanciaGeografica.kilometros(4.7110, -74.0721, 6.2442, -75.5812), km, 1e-9);
    }
}
