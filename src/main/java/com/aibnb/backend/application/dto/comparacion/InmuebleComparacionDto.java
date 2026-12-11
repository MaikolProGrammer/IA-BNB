package com.aibnb.backend.application.dto.comparacion;

import java.math.BigDecimal;
import java.util.List;

/** Datos normalizados de una publicación para presentarla en la matriz comparativa. */
public record InmuebleComparacionDto(
        Long publicacionId,
        String titulo,
        String urlPortada,
        String tipoInmueble,
        String municipio,
        String departamento,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        BigDecimal precioPorNoche,
        String moneda,
        BigDecimal areaM2,
        BigDecimal precioPorM2,
        int habitaciones,
        int camas,
        int banos,
        int maxHuespedes,
        List<String> comodidades) {
}
