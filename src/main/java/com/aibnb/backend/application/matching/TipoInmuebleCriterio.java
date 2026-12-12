package com.aibnb.backend.application.matching;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Cumple del todo si es el tipo de inmueble pedido, y nada si no. */
@Component
public class TipoInmuebleCriterio implements CriterioCoincidencia {

    @Override
    public String nombre() {
        return "Tipo de inmueble";
    }

    @Override
    public double peso() {
        return 1;
    }

    @Override
    public Optional<Double> evaluar(Publicacion publicacion, PreferenciasDto preferencias) {
        if (preferencias.tipoInmuebleId() == null) {
            return Optional.empty();
        }
        boolean coincide = preferencias.tipoInmuebleId()
                .equals(publicacion.getInmueble().getTipoInmueble().getId());
        return Optional.of(coincide ? 1.0 : 0.0);
    }
}
