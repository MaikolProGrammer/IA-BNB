package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

/** Clave compuesta de la tabla puente {@code inmueble_comodidad}. */
@Embeddable
public record InmuebleComodidadId(
        @Column(name = "inmueble_id") Long inmuebleId,
        @Column(name = "comodidad_id") Long comodidadId) implements Serializable {
}
