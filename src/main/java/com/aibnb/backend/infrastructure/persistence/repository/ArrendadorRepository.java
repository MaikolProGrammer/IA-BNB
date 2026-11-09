package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArrendadorRepository extends JpaRepository<Arrendador, Long> {

    Optional<Arrendador> findByCuentaUsuarioId(Long cuentaUsuarioId);
}
