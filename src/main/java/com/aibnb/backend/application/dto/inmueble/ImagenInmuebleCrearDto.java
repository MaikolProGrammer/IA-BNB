package com.aibnb.backend.application.dto.inmueble;

/** Nueva imagen de un inmueble. */
public record ImagenInmuebleCrearDto(
        String url,
        int posicion,
        boolean esPortada) {
}
