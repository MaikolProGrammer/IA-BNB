package com.aibnb.backend.application.dto.inmueble;

import java.math.BigDecimal;
import java.util.Set;

/** Datos editables de un inmueble. Las imágenes se gestionan por separado. */
public record InmuebleActualizarDto(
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
        Set<Long> comodidadIds) {
}
