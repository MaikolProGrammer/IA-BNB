package com.aibnb.backend.application.dto.publicacion;

import java.math.BigDecimal;
import java.util.Set;

/** Criterios de búsqueda del visitante; todos son opcionales. */
public record PublicacionFiltroDto(
        String q,
        Long departamentoId,
        Long municipioId,
        Long tipoInmuebleId,
        BigDecimal precioMin,
        BigDecimal precioMax,
        Integer huespedes,
        Integer habitaciones,
        Set<Long> comodidadIds) {
}
