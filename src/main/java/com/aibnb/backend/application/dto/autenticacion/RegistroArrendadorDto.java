package com.aibnb.backend.application.dto.autenticacion;

import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;

public record RegistroArrendadorDto(
                String correo,
                String contrasena,
                ArrendadorCrearDto perfil) {
}