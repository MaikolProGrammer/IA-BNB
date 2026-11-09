package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.Comodidad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComodidadRepository extends JpaRepository<Comodidad, Long> {

    Optional<Comodidad> findByCodigo(String codigo);
}
