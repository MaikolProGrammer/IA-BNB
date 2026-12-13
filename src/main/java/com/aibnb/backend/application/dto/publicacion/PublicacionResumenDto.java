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
        String urlPortada,
        Double distanciaKm) {

    /** Copia del resumen con la distancia (km) al punto de búsqueda. */
    public PublicacionResumenDto conDistancia(Double km) {
        return new PublicacionResumenDto(id, titulo, precioPorNoche, moneda, tipoInmueble,
                municipio, maxHuespedes, urlPortada, km);
    }
}
