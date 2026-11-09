package com.aibnb.backend.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "inmueble")
@SQLDelete(sql = "UPDATE inmueble SET eliminado_en = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("eliminado_en IS NULL")
public class Inmueble extends EntidadAuditable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arrendador_id", nullable = false)
    private Arrendador arrendador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_inmueble_id", nullable = false)
    private TipoInmueble tipoInmueble;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "municipio_id", nullable = false)
    private Municipio municipio;

    @Column(name = "direccion", nullable = false, length = 255)
    private String direccion;

    @Column(name = "latitud", precision = 9, scale = 6)
    private BigDecimal latitud;

    @Column(name = "longitud", precision = 9, scale = 6)
    private BigDecimal longitud;

    @Column(name = "max_huespedes", nullable = false)
    private int maxHuespedes;

    @Column(name = "habitaciones", nullable = false)
    private int habitaciones;

    @Column(name = "camas", nullable = false)
    private int camas;

    @Column(name = "banos", nullable = false)
    private int banos;

    @Column(name = "area_m2", precision = 8, scale = 2)
    private BigDecimal areaM2;

    @Column(name = "eliminado_en")
    private Instant eliminadoEn;

    @OneToMany(mappedBy = "inmueble", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @OrderBy("posicion ASC")
    private List<ImagenInmueble> imagenes = new ArrayList<>();

    @OneToMany(mappedBy = "inmueble", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<InmuebleComodidad> comodidades = new ArrayList<>();

    public Arrendador getArrendador() {
        return arrendador;
    }

    public void setArrendador(Arrendador arrendador) {
        this.arrendador = arrendador;
    }

    public TipoInmueble getTipoInmueble() {
        return tipoInmueble;
    }

    public void setTipoInmueble(TipoInmueble tipoInmueble) {
        this.tipoInmueble = tipoInmueble;
    }

    public Municipio getMunicipio() {
        return municipio;
    }

    public void setMunicipio(Municipio municipio) {
        this.municipio = municipio;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public BigDecimal getLatitud() {
        return latitud;
    }

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
    }

    public BigDecimal getLongitud() {
        return longitud;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
    }

    public int getMaxHuespedes() {
        return maxHuespedes;
    }

    public void setMaxHuespedes(int maxHuespedes) {
        this.maxHuespedes = maxHuespedes;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getCamas() {
        return camas;
    }

    public void setCamas(int camas) {
        this.camas = camas;
    }

    public int getBanos() {
        return banos;
    }

    public void setBanos(int banos) {
        this.banos = banos;
    }

    public BigDecimal getAreaM2() {
        return areaM2;
    }

    public void setAreaM2(BigDecimal areaM2) {
        this.areaM2 = areaM2;
    }

    public Instant getEliminadoEn() {
        return eliminadoEn;
    }

    public void setEliminadoEn(Instant eliminadoEn) {
        this.eliminadoEn = eliminadoEn;
    }

    public List<ImagenInmueble> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<ImagenInmueble> imagenes) {
        this.imagenes = imagenes;
    }

    public List<InmuebleComodidad> getComodidades() {
        return comodidades;
    }

    public void setComodidades(List<InmuebleComodidad> comodidades) {
        this.comodidades = comodidades;
    }
}
