package com.aibnb.backend.application.dto.publicacion;

import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import java.math.BigDecimal;
import java.time.Instant;

/** Publicación vista por su arrendador. */
public record PublicacionRespuestaDto(
        Long id,
        Long inmuebleId,
        String titulo,
        String descripcion,
        BigDecimal precioPorNoche,
        String moneda,
        EstadoPublicacion estado,
        Instant publicadaEn,
        Instant creadoEn,
        Instant actualizadoEn) {
}
