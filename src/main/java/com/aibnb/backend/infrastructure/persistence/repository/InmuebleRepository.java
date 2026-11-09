package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InmuebleRepository extends JpaRepository<Inmueble, Long> {

    Page<Inmueble> findByArrendadorId(Long arrendadorId, Pageable pageable);

    Optional<Inmueble> findByIdAndArrendadorId(Long id, Long arrendadorId);
}
