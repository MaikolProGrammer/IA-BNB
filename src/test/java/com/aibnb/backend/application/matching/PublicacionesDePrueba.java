package com.aibnb.backend.application.matching;

import com.aibnb.backend.infrastructure.persistence.entity.Comodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Departamento;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.entity.TipoInmueble;
import java.math.BigDecimal;
import java.time.Instant;

/** Construye publicaciones en memoria (sin base de datos) para probar el motor de coincidencia. */
public final class PublicacionesDePrueba {

    private PublicacionesDePrueba() {
    }

    public static Departamento departamento(long id) {
        Departamento d = new Departamento();
        d.setId(id);
        d.setNombre("Departamento " + id);
        return d;
    }

    public static Municipio municipio(long id, Departamento departamento) {
        Municipio m = new Municipio();
        m.setId(id);
        m.setNombre("Municipio " + id);
        m.setDepartamento(departamento);
        return m;
    }

    public static TipoInmueble tipo(long id) {
        TipoInmueble t = new TipoInmueble();
        t.setId(id);
        t.setNombre("Tipo " + id);
        return t;
    }

    public static Comodidad comodidad(long id) {
        Comodidad c = new Comodidad();
        c.setId(id);
        c.setNombre("Comodidad " + id);
        return c;
    }

    public static Publicacion publicacion(long id, String precio, int huespedes, int habitaciones,
                                          Municipio municipio, TipoInmueble tipo, Comodidad... comodidades) {
        Inmueble inmueble = new Inmueble();
        inmueble.setMunicipio(municipio);
        inmueble.setTipoInmueble(tipo);
        inmueble.setMaxHuespedes(huespedes);
        inmueble.setHabitaciones(habitaciones);
        for (Comodidad c : comodidades) {
            inmueble.getComodidades().add(new InmuebleComodidad(inmueble, c));
        }

        Publicacion p = new Publicacion();
        p.setId(id);
        p.setTitulo("Publicación " + id);
        p.setDescripcion("Descripción " + id);
        p.setPrecioPorNoche(new BigDecimal(precio));
        p.setMoneda("COP");
        p.setEstado(EstadoPublicacion.PUBLICADA);
        p.setPublicadaEn(Instant.parse("2026-01-01T00:00:00Z").plusSeconds(id));
        p.setInmueble(inmueble);
        return p;
    }
}
