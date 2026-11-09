package com.aibnb.backend.application.dto.catalogo;

/** Municipio de Colombia con su departamento. */
public record MunicipioDto(
        Long id,
        String codigoDane,
        String nombre,
        DepartamentoDto departamento) {
}
