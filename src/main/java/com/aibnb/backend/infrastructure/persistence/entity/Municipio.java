package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "municipio")
public class Municipio extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departamento_id", nullable = false)
    private Departamento departamento;

    @Column(name = "codigo_dane", nullable = false, unique = true, length = 10)
    private String codigoDane;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public String getCodigoDane() {
        return codigoDane;
    }

    public void setCodigoDane(String codigoDane) {
        this.codigoDane = codigoDane;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
