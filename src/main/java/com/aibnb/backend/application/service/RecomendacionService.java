package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.RecomendacionDto;
import java.util.List;

/** Motor de coincidencia (FR-05): clasifica las publicaciones según las preferencias del usuario. */
public interface RecomendacionService {

    /**
     * Las {@code limite} publicaciones PUBLICADAS que mejor coinciden, de mayor a menor puntaje.
     *
     * @throws IllegalArgumentException si no se expresó ninguna preferencia
     */
    List<RecomendacionDto> recomendar(PreferenciasDto preferencias, int limite);
}
