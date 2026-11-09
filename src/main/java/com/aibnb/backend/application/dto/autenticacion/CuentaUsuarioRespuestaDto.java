package com.aibnb.backend.application.dto.autenticacion;

import com.aibnb.backend.application.dto.catalogo.RolDto;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import java.time.Instant;

/** Datos públicos de una cuenta de usuario (nunca incluye el hash de la contraseña). */
public record CuentaUsuarioRespuestaDto(
        Long id,
        String correo,
        RolDto rol,
        EstadoCuenta estado,
        Instant ultimoAccesoEn,
        Instant creadoEn) {
}
