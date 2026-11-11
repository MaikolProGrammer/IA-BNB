package com.aibnb.backend.application.dto.autenticacion;

/** Token emitido tras un inicio de sesión exitoso. */
public record RespuestaAutenticacionDto(
                String token,
                long expiraEnSegundos) {
}
