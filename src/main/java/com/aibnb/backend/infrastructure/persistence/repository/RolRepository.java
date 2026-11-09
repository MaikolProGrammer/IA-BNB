package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.Rol;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);
}
