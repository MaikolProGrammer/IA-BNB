package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.TipoInmueble;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoInmuebleRepository extends JpaRepository<TipoInmueble, Long> {

    Optional<TipoInmueble> findByCodigo(String codigo);
}
