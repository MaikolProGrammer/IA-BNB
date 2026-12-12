package com.aibnb.backend.application.dto.recomendacion;

import com.aibnb.backend.application.dto.publicacion.PublicacionResumenDto;
import java.util.List;

/** Una publicación recomendada con su porcentaje de coincidencia (0 a 100) y el desglose por criterio. */
public record RecomendacionDto(
        PublicacionResumenDto publicacion,
        int puntaje,
        List<DetalleCriterioDto> desglose) {
}
