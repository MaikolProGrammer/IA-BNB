package com.aibnb.backend.application.matching;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.Optional;

/**
 * Un criterio del motor de coincidencia. Agregar uno nuevo es crear otro {@code @Component}: el
 * motor recibe todos los criterios registrados y no cambia.
 */
public interface CriterioCoincidencia {

    /** Nombre mostrado al usuario en el desglose. */
    String nombre();

    /** Importancia relativa del criterio dentro del puntaje total. */
    double peso();

    /**
     * Cumplimiento de la publicación entre 0.0 y 1.0, o vacío si el usuario no expresó la
     * preferencia que este criterio evalúa (en ese caso no cuenta ni suma ni resta).
     */
    Optional<Double> evaluar(Publicacion publicacion, PreferenciasDto preferencias);
}
