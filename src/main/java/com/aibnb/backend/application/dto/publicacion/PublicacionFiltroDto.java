package com.aibnb.backend.application.dto.publicacion;

import java.math.BigDecimal;
import java.util.Set;

/** Criterios de búsqueda del visitante; todos son opcionales. lat/lng/radioKm activan el filtro "cerca de". */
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

    /** Hay ubicación utilizable solo si las tres piezas existen y son válidas. */
    public boolean tieneUbicacion() {
        return lat != null && lng != null && radioKm != null
                && lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180
                && radioKm > 0 && radioKm <= 500;
    }
}
