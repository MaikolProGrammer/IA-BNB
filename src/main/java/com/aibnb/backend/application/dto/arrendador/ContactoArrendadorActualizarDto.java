package com.aibnb.backend.application.dto.arrendador;

/** Cambios a un medio de contacto existente. */
public record ContactoArrendadorActualizarDto(
        Long tipoContactoId,
        String valor,
        boolean esPrincipal) {
}
