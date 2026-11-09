package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImagenInmuebleRepository extends JpaRepository<ImagenInmueble, Long> {

    List<ImagenInmueble> findByInmuebleIdOrderByPosicionAsc(Long inmuebleId);

    Optional<ImagenInmueble> findByIdAndInmuebleId(Long id, Long inmuebleId);
}
