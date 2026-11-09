package com.aibnb.backend.application.dto.catalogo;

/** Fila de una tabla maestra con código y nombre (tipo de documento, tipo de contacto, tipo de inmueble, comodidad). */
public record CatalogoDto(
        Long id,
        String codigo,
        String nombre) {
}
