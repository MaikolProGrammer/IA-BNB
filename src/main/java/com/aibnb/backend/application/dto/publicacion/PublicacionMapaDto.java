package com.aibnb.backend.application.dto.publicacion;

import java.math.BigDecimal;

public record PublicacionMapaDto(
        Long id,
        String titulo,
        BigDecimal precioPorNoche,
        String moneda,
        String municipio,
        BigDecimal latitud,
        BigDecimal longitud,
        String urlPortada
) {}