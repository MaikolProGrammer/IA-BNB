package com.aibnb.backend.application.dto.arrendador;

import java.util.List;

public record ArrendadorCrearDto(
        Long tipoDocumentoId,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String urlFotoPerfil,
        String biografia,
        List<ContactoArrendadorCrearDto> contactos
) {
}