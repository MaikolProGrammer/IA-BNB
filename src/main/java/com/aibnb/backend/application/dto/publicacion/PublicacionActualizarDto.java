package com.aibnb.backend.application.dto.publicacion;

import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import java.math.BigDecimal;

/** Datos editables de una publicación, incluido su estado. */
public record PublicacionActualizarDto(
        String titulo,
        String descripcion,
        BigDecimal precioPorNoche,
        String moneda,
        EstadoPublicacion estado) {
}
