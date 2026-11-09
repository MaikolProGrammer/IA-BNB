package com.aibnb.backend.application.dto.arrendador;

/** Nuevo medio de contacto del arrendador. */
public record ContactoArrendadorCrearDto(
        Long tipoContactoId,
        String valor,
        boolean esPrincipal) {
}
