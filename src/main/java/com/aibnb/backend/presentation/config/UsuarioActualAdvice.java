package com.aibnb.backend.presentation.config;

import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Expone el correo del usuario autenticado a todas las vistas (null si es un visitante). */
@ControllerAdvice
public class UsuarioActualAdvice {

    @ModelAttribute("usuarioActual")
    public String usuarioActual(@AuthenticationPrincipal CuentaUsuarioDetails usuario) {
        return usuario == null ? null : usuario.getUsername();
    }
}
