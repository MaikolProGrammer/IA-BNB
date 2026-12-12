package com.aibnb.backend.application.dto.recomendacion;

import java.util.List;

/**
 * Resultado de pedir recomendaciones. Si {@code hayCoincidencias} es falso, ningún inmueble alcanza el
 * umbral: {@code recomendaciones} trae, como mucho, las opciones más cercanas y {@code mensaje} explica
 * la situación para que el usuario amplíe o modifique la búsqueda. Con coincidencias, {@code mensaje} es null.
 */
public record ResultadoRecomendacionDto(
        List<RecomendacionDto> recomendaciones,
        boolean hayCoincidencias,
        int umbralCoincidencia,
        String mensaje) {
}
