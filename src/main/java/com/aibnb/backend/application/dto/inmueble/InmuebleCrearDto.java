package com.aibnb.backend.application.dto.inmueble;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Datos para registrar un inmueble; el arrendador se toma de la sesión. */
public record InmuebleCrearDto(
        Long tipoInmuebleId,
        Long municipioId,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        int maxHuespedes,
        int habitaciones,
        int camas,
        int banos,
        BigDecimal areaM2,
        Set<Long> comodidadIds,
        List<ImagenInmuebleCrearDto> imagenes) {
}
