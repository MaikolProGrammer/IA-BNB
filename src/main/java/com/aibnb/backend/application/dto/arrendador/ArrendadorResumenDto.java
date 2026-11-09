package com.aibnb.backend.application.dto.arrendador;

/** Datos del arrendador visibles para un visitante. */
public record ArrendadorResumenDto(
        Long id,
        String nombres,
        String apellidos,
        String urlFotoPerfil,
        String biografia) {
}
