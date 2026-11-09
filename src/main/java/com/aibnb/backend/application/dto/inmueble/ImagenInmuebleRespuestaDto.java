package com.aibnb.backend.application.dto.inmueble;

/** Imagen de un inmueble. */
public record ImagenInmuebleRespuestaDto(
        Long id,
        String url,
        int posicion,
        boolean esPortada) {
}
