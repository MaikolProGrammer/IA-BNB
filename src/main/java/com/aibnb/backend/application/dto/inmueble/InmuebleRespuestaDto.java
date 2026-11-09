package com.aibnb.backend.application.dto.inmueble;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Inmueble con su catálogo, ubicación, comodidades e imágenes. */
public record InmuebleRespuestaDto(
        Long id,
        Long arrendadorId,
        CatalogoDto tipoInmueble,
        MunicipioDto municipio,
        String direccion,
        BigDecimal latitud,
        BigDecimal longitud,
        int maxHuespedes,
        int habitaciones,
        int camas,
        int banos,
        BigDecimal areaM2,
        List<CatalogoDto> comodidades,
        List<ImagenInmuebleRespuestaDto> imagenes,
        Instant creadoEn,
        Instant actualizadoEn) {
}
