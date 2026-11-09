package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "imagen_inmueble")
public class ImagenInmueble extends EntidadAuditable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inmueble_id", nullable = false)
    private Inmueble inmueble;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "posicion", nullable = false)
    private int posicion;

    @Column(name = "es_portada", nullable = false)
    private boolean esPortada = false;

    public Inmueble getInmueble() {
        return inmueble;
    }

    public void setInmueble(Inmueble inmueble) {
        this.inmueble = inmueble;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public boolean isEsPortada() {
        return esPortada;
    }

    public void setEsPortada(boolean esPortada) {
        this.esPortada = esPortada;
    }
}
