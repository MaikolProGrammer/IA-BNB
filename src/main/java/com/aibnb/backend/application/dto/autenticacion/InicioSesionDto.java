package com.aibnb.backend.application.dto.autenticacion;

/** Credenciales para iniciar sesión. */
public record InicioSesionDto(
        String correo,
        String contrasena) {
}
