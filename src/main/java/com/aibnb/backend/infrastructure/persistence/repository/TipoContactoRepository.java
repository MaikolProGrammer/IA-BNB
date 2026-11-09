package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.TipoContacto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoContactoRepository extends JpaRepository<TipoContacto, Long> {

    Optional<TipoContacto> findByCodigo(String codigo);
}
