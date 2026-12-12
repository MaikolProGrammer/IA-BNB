package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.RecomendacionDto;
import com.aibnb.backend.application.dto.recomendacion.ResultadoRecomendacionDto;
import java.util.List;

/** Motor de coincidencia (FR-05): clasifica las publicaciones según las preferencias del usuario. */
public interface RecomendacionService {

    /**
     * Las {@code limite} publicaciones PUBLICADAS que mejor coinciden, de mayor a menor puntaje.
     *
     * @throws IllegalArgumentException si no se expresó ninguna preferencia
     */
    List<RecomendacionDto> recomendar(PreferenciasDto preferencias, int limite);

    /**
     * Las publicaciones que realmente cumplen las preferencias (puntaje igual o superior al umbral). Si
     * ninguna las cumple, lo indica con un mensaje y devuelve solo las opciones más cercanas para que el
     * usuario pueda ampliar o modificar su búsqueda.
     *
     * @throws IllegalArgumentException si no se expresó ninguna preferencia
     */
    ResultadoRecomendacionDto buscarCoincidencias(PreferenciasDto preferencias, int limite);
}
