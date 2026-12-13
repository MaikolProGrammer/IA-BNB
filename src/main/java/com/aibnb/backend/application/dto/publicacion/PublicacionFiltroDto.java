package com.aibnb.backend.application.dto.publicacion;

import java.math.BigDecimal;
import java.util.Set;

/** Criterios de búsqueda del visitante; todos son opcionales. lat/lng activan el cálculo de distancia (NR-04); radioKm, opcional, además limita los resultados. */
public record PublicacionFiltroDto(
        String q,
        Long departamentoId,
        Long municipioId,
        Long tipoInmuebleId,
        BigDecimal precioMin,
        BigDecimal precioMax,
        Integer huespedes,
        Integer habitaciones,
        Set<Long> comodidadIds,
        Double lat,
        Double lng,
        Double radioKm) {

    /** Hay ubicación del usuario utilizable: lat y lng presentes y dentro de rango. */
    public boolean tieneUbicacion() {
        return lat != null && lng != null
                && lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180;
    }

    /** Además de la ubicación, hay un radio válido que limita los resultados (opcional). */
    public boolean tieneRadio() {
        return tieneUbicacion() && radioKm != null && radioKm > 0 && radioKm <= 500;
    }
}
