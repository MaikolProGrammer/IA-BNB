package com.aibnb.backend.application.dto.publicacion;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import java.math.BigDecimal;

/** Tarjeta de un resultado de búsqueda. */
public record PublicacionResumenDto(
        Long id,
        String titulo,
        BigDecimal precioPorNoche,
        String moneda,
        CatalogoDto tipoInmueble,
        MunicipioDto municipio,
        int maxHuespedes,
        String urlPortada) {
}
