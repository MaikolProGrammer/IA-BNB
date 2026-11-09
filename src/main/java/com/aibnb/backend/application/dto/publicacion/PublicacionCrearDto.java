package com.aibnb.backend.application.dto.publicacion;

import java.math.BigDecimal;

/** Datos para crear una publicación (nace en BORRADOR). */
public record PublicacionCrearDto(
        Long inmuebleId,
        String titulo,
        String descripcion,
        BigDecimal precioPorNoche,
        String moneda) {
}
