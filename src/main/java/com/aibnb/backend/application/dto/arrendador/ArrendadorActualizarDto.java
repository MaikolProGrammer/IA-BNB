package com.aibnb.backend.application.dto.arrendador;

/** Datos editables del perfil del arrendador. Todos opcionales: un valor nulo significa "no cambiar" (PATCH). */
public record ArrendadorActualizarDto(
        Long tipoDocumentoId,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String urlFotoPerfil,
        String biografia) {
}
