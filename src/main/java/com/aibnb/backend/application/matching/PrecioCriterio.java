package com.aibnb.backend.application.matching;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Dentro del presupuesto cumple del todo; por encima, el cumplimiento baja linealmente hasta 0 al duplicarlo. */
@Component
public class PrecioCriterio implements CriterioCoincidencia {

    @Override
    public String nombre() {
        return "Precio";
    }

    @Override
    public double peso() {
        return 3;
    }

    @Override
    public Optional<Double> evaluar(Publicacion publicacion, PreferenciasDto preferencias) {
        BigDecimal presupuesto = preferencias.presupuestoMax();
        if (presupuesto == null || presupuesto.signum() <= 0) {
            return Optional.empty();
        }
        BigDecimal precio = publicacion.getPrecioPorNoche();
        if (precio.compareTo(presupuesto) <= 0) {
            return Optional.of(1.0);
        }
        BigDecimal exceso = precio.subtract(presupuesto).divide(presupuesto, MathContext.DECIMAL64);
        return Optional.of(Math.max(0.0, 1.0 - exceso.doubleValue()));
    }
}
