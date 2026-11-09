package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PublicacionRepository extends JpaRepository<Publicacion, Long>, JpaSpecificationExecutor<Publicacion> {

    List<Publicacion> findByInmuebleId(Long inmuebleId);

    Optional<Publicacion> findByIdAndEstado(Long id, EstadoPublicacion estado);
}
