package com.aibnb.backend.application.matching;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Huéspedes y habitaciones: cumple del todo si alcanza; si no, cumple en proporción a lo que ofrece. */
@Component
public class CapacidadCriterio implements CriterioCoincidencia {

    @Override
    public String nombre() {
        return "Capacidad";
    }

    @Override
    public double peso() {
        return 2;
    }

    @Override
    public Optional<Double> evaluar(Publicacion publicacion, PreferenciasDto preferencias) {
        Inmueble inmueble = publicacion.getInmueble();
        List<Double> parciales = new ArrayList<>();
        if (preferencias.huespedes() != null && preferencias.huespedes() > 0) {
            parciales.add(proporcion(inmueble.getMaxHuespedes(), preferencias.huespedes()));
        }
        if (preferencias.habitaciones() != null && preferencias.habitaciones() > 0) {
            parciales.add(proporcion(inmueble.getHabitaciones(), preferencias.habitaciones()));
        }
        return parciales.stream().mapToDouble(Double::doubleValue).average().stream().boxed().findFirst();
    }

    private static double proporcion(int ofrecido, int pedido) {
        return Math.min(1.0, (double) ofrecido / pedido);
    }
}
