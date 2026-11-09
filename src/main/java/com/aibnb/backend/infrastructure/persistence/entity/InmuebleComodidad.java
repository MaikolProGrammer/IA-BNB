package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "inmueble_comodidad")
public class InmuebleComodidad {

    @EmbeddedId
    private InmuebleComodidadId id;

    @MapsId("inmuebleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inmueble_id", nullable = false)
    private Inmueble inmueble;

    @MapsId("comodidadId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comodidad_id", nullable = false)
    private Comodidad comodidad;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    protected InmuebleComodidad() {
    }

    public InmuebleComodidad(Inmueble inmueble, Comodidad comodidad) {
        this.id = new InmuebleComodidadId(inmueble.getId(), comodidad.getId());
        this.inmueble = inmueble;
        this.comodidad = comodidad;
    }

    public InmuebleComodidadId getId() {
        return id;
    }

    public Inmueble getInmueble() {
        return inmueble;
    }

    public Comodidad getComodidad() {
        return comodidad;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
