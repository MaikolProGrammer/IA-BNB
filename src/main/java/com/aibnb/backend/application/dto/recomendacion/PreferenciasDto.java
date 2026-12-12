package com.aibnb.backend.application.dto.recomendacion;

import java.math.BigDecimal;
import java.util.Set;

/** Preferencias del arrendatario para el motor de coincidencia; todas son opcionales. */
public record PreferenciasDto(
        BigDecimal presupuestoMax,
        Integer huespedes,
        Integer habitaciones,
        Long departamentoId,
        Long municipioId,
        Long tipoInmuebleId,
        Set<Long> comodidadIds) {

    /** {@code true} si el usuario no expresó ninguna preferencia. */
    public boolean estaVacia() {
        return presupuestoMax == null
                && huespedes == null
                && habitaciones == null
                && departamentoId == null
                && municipioId == null
                && tipoInmuebleId == null
                && (comodidadIds == null || comodidadIds.isEmpty());
    }
}
