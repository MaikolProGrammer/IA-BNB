package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "publicacion")
@SQLDelete(sql = "UPDATE publicacion SET eliminado_en = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("eliminado_en IS NULL")
public class Publicacion extends EntidadAuditable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inmueble_id", nullable = false)
    private Inmueble inmueble;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "text")
    private String descripcion;

    @Column(name = "precio_por_noche", nullable = false, precision = 14, scale = 2)
    private BigDecimal precioPorNoche;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda = "COP";

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPublicacion estado = EstadoPublicacion.BORRADOR;

    @Column(name = "publicada_en")
    private Instant publicadaEn;

    @Column(name = "eliminado_en")
    private Instant eliminadoEn;

    public Inmueble getInmueble() {
        return inmueble;
    }

    public void setInmueble(Inmueble inmueble) {
        this.inmueble = inmueble;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioPorNoche() {
        return precioPorNoche;
    }

    public void setPrecioPorNoche(BigDecimal precioPorNoche) {
        this.precioPorNoche = precioPorNoche;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public EstadoPublicacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoPublicacion estado) {
        this.estado = estado;
    }

    public Instant getPublicadaEn() {
        return publicadaEn;
    }

    public void setPublicadaEn(Instant publicadaEn) {
        this.publicadaEn = publicadaEn;
    }

    public Instant getEliminadoEn() {
        return eliminadoEn;
    }

    public void setEliminadoEn(Instant eliminadoEn) {
        this.eliminadoEn = eliminadoEn;
    }
}
