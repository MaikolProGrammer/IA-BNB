package com.aibnb.backend.application.dto.catalogo;

/** Rol de una cuenta de usuario. */
public record RolDto(
        Long id,
        String nombre,
        String descripcion) {
}
