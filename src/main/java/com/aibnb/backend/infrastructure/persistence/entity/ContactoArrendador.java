package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "contacto_arrendador")
public class ContactoArrendador extends EntidadAuditable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arrendador_id", nullable = false)
    private Arrendador arrendador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_contacto_id", nullable = false)
    private TipoContacto tipoContacto;

    @Column(name = "valor", nullable = false, length = 255)
    private String valor;

    @Column(name = "es_principal", nullable = false)
    private boolean esPrincipal = false;

    public Arrendador getArrendador() {
        return arrendador;
    }

    public void setArrendador(Arrendador arrendador) {
        this.arrendador = arrendador;
    }

    public TipoContacto getTipoContacto() {
        return tipoContacto;
    }

    public void setTipoContacto(TipoContacto tipoContacto) {
        this.tipoContacto = tipoContacto;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public boolean isEsPrincipal() {
        return esPrincipal;
    }

    public void setEsPrincipal(boolean esPrincipal) {
        this.esPrincipal = esPrincipal;
    }
}
