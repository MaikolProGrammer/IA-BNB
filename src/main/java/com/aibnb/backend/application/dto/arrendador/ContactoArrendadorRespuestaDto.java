package com.aibnb.backend.application.dto.arrendador;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;

/** Medio de contacto del arrendador. */
public record ContactoArrendadorRespuestaDto(
        Long id,
        CatalogoDto tipoContacto,
        String valor,
        boolean esPrincipal) {
}
