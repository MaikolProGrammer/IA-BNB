package com.aibnb.backend.application.matching;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Mismo municipio cumple del todo; mismo departamento, a medias; en otro lugar, nada. */
@Component
public class UbicacionCriterio implements CriterioCoincidencia {

    @Override
    public String nombre() {
        return "Ubicación";
    }

    @Override
    public double peso() {
        return 3;
    }

    @Override
    public Optional<Double> evaluar(Publicacion publicacion, PreferenciasDto preferencias) {
        Municipio municipio = publicacion.getInmueble().getMunicipio();
        boolean mismoDepartamento = preferencias.departamentoId() != null
                && preferencias.departamentoId().equals(municipio.getDepartamento().getId());

        if (preferencias.municipioId() != null) {
            if (preferencias.municipioId().equals(municipio.getId())) {
                return Optional.of(1.0);
            }
            return Optional.of(mismoDepartamento ? 0.5 : 0.0);
        }
        if (preferencias.departamentoId() != null) {
            return Optional.of(mismoDepartamento ? 1.0 : 0.0);
        }
        return Optional.empty();
    }
}
