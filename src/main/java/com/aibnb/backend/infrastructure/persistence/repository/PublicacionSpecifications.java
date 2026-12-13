package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.application.dto.publicacion.PublicacionFiltroDto;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Construye la consulta dinámica de búsqueda de publicaciones del visitante.
 * Solo devuelve publicaciones PUBLICADA cuyo inmueble no esté eliminado.
 * Se usa con {@code PublicacionRepository.findAll(Specification, Pageable)}.
 */
public final class PublicacionSpecifications {

    private PublicacionSpecifications() {
    }

    public static Specification<Publicacion> conFiltro(PublicacionFiltroDto filtro) {
        return (root, query, cb) -> {
            Join<Publicacion, Inmueble> inmueble = root.join("inmueble");
            List<Predicate> condiciones = new ArrayList<>();

            condiciones.add(cb.equal(root.get("estado"), EstadoPublicacion.PUBLICADA));
            condiciones.add(cb.isNull(inmueble.get("eliminadoEn")));

            if (filtro.q() != null && !filtro.q().isBlank()) {
                String patron = "%" + filtro.q().trim().toLowerCase() + "%";
                condiciones.add(cb.or(
                        cb.like(cb.lower(root.get("titulo")), patron),
                        cb.like(cb.lower(root.get("descripcion")), patron)));
            }
            if (filtro.municipioId() != null) {
                condiciones.add(cb.equal(inmueble.get("municipio").get("id"), filtro.municipioId()));
            }
            if (filtro.departamentoId() != null) {
                condiciones.add(cb.equal(
                        inmueble.get("municipio").get("departamento").get("id"), filtro.departamentoId()));
            }
            if (filtro.tipoInmuebleId() != null) {
                condiciones.add(cb.equal(inmueble.get("tipoInmueble").get("id"), filtro.tipoInmuebleId()));
            }
            if (filtro.precioMin() != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.get("precioPorNoche"), filtro.precioMin()));
            }
            if (filtro.precioMax() != null) {
                condiciones.add(cb.lessThanOrEqualTo(root.get("precioPorNoche"), filtro.precioMax()));
            }
            if (filtro.huespedes() != null) {
                condiciones.add(cb.greaterThanOrEqualTo(inmueble.get("maxHuespedes"), filtro.huespedes()));
            }
            if (filtro.habitaciones() != null) {
                condiciones.add(cb.greaterThanOrEqualTo(inmueble.get("habitaciones"), filtro.habitaciones()));
            }
            if (filtro.tieneUbicacion()) {
                // Filtro grueso (rectángulo) en SQL; la distancia exacta se afina en el servicio con Haversine.
                double deltaLat = filtro.radioKm() / 111.32;
                double deltaLng = filtro.radioKm()
                        / (111.32 * Math.max(Math.cos(Math.toRadians(filtro.lat())), 0.01));
                condiciones.add(cb.between(inmueble.<BigDecimal>get("latitud"),
                        BigDecimal.valueOf(filtro.lat() - deltaLat), BigDecimal.valueOf(filtro.lat() + deltaLat)));
                condiciones.add(cb.between(inmueble.<BigDecimal>get("longitud"),
                        BigDecimal.valueOf(filtro.lng() - deltaLng), BigDecimal.valueOf(filtro.lng() + deltaLng)));
            }
            if (filtro.comodidadIds() != null) {
                // El inmueble debe tener TODAS las comodidades pedidas.
                for (Long comodidadId : filtro.comodidadIds()) {
                    Subquery<Long> tiene = query.subquery(Long.class);
                    var ic = tiene.from(InmuebleComodidad.class);
                    tiene.select(cb.literal(1L)).where(
                            cb.equal(ic.get("inmueble"), inmueble),
                            cb.equal(ic.get("comodidad").get("id"), comodidadId));
                    condiciones.add(cb.exists(tiene));
                }
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
