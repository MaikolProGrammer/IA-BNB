package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;

/** Superclase de todas las entidades: solo aporta la clave primaria. */
@MappedSuperclass
public abstract class EntidadBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
