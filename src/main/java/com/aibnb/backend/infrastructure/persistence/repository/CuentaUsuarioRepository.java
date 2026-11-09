package com.aibnb.backend.infrastructure.persistence.repository;

import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaUsuarioRepository extends JpaRepository<CuentaUsuario, Long> {

    Optional<CuentaUsuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
