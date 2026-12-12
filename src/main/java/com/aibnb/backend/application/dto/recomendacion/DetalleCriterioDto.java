package com.aibnb.backend.application.dto.recomendacion;

/** Aporte de un criterio al puntaje de una publicación (cumplimiento de 0 a 100). */
public record DetalleCriterioDto(String criterio, int cumplimiento) {
}
