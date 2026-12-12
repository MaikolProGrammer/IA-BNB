package com.aibnb.backend.application.matching;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Cumple en proporción a cuántas de las comodidades pedidas tiene el inmueble. */
@Component
public class ComodidadesCriterio implements CriterioCoincidencia {

    @Override
    public String nombre() {
        return "Comodidades";
    }

    @Override
    public double peso() {
        return 2;
    }

    @Override
    public Optional<Double> evaluar(Publicacion publicacion, PreferenciasDto preferencias) {
        Set<Long> pedidas = preferencias.comodidadIds();
        if (pedidas == null || pedidas.isEmpty()) {
            return Optional.empty();
        }
        Set<Long> ofrecidas = publicacion.getInmueble().getComodidades().stream()
                .map(InmuebleComodidad::getComodidad)
                .map(c -> c.getId())
                .collect(Collectors.toSet());
        long cubiertas = pedidas.stream().filter(ofrecidas::contains).count();
        return Optional.of((double) cubiertas / pedidas.size());
    }
}
