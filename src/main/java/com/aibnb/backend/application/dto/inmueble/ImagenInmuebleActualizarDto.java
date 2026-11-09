package com.aibnb.backend.application.dto.inmueble;

/** Cambios a una imagen existente. */
public record ImagenInmuebleActualizarDto(
        int posicion,
        boolean esPortada) {
}
