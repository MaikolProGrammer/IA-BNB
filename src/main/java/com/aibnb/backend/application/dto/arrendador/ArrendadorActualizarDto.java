package com.aibnb.backend.application.dto.arrendador;

/** Datos editables del perfil del arrendador. */
public record ArrendadorActualizarDto(
        Long tipoDocumentoId,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String urlFotoPerfil,
        String biografia) {
}
