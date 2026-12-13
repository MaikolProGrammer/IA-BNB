package com.aibnb.backend.application.dto.publicacion;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PublicacionFiltroDtoTest {

    private static PublicacionFiltroDto conUbicacion(Double lat, Double lng, Double radioKm) {
        return new PublicacionFiltroDto(null, null, null, null, null, null, null, null, null, lat, lng, radioKm);
    }

    @Test
    void ubicacionSinRadioActivaElCalculoDeDistanciaPeroNoElLimite() {
        var f = conUbicacion(4.7, -74.0, null);
        assertTrue(f.tieneUbicacion());
        assertFalse(f.tieneRadio());
    }

    @Test
    void ubicacionConRadioActivaAmbos() {
        var f = conUbicacion(4.7, -74.0, 10.0);
        assertTrue(f.tieneUbicacion());
        assertTrue(f.tieneRadio());
    }

    @Test
    void sinUbicacionNadaSeActivaAunqueHayaRadio() {
        var f = conUbicacion(null, null, 10.0);
        assertFalse(f.tieneUbicacion());
        assertFalse(f.tieneRadio());
    }

    @Test
    void coordenadasFueraDeRangoSeIgnoran() {
        assertFalse(conUbicacion(999.0, -74.0, 10.0).tieneUbicacion());
        assertFalse(conUbicacion(4.7, -200.0, null).tieneUbicacion());
    }

    @Test
    void radioInvalidoSeIgnoraPeroLaUbicacionSigueValida() {
        assertFalse(conUbicacion(4.7, -74.0, 0.0).tieneRadio());
        assertFalse(conUbicacion(4.7, -74.0, 9999.0).tieneRadio());
        assertTrue(conUbicacion(4.7, -74.0, 9999.0).tieneUbicacion());
    }
}
