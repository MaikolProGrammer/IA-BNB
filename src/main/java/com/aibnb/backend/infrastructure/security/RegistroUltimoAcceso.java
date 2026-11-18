package com.aibnb.backend.infrastructure.security;

import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import java.time.Instant;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Guarda la fecha del último acceso cada vez que alguien inicia sesión con credenciales. */
@Component
public class RegistroUltimoAcceso {

    private final CuentaUsuarioRepository cuentaUsuarioRepository;

    public RegistroUltimoAcceso(CuentaUsuarioRepository cuentaUsuarioRepository) {
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
    }

    @EventListener
    @Transactional
    public void alIniciarSesion(AuthenticationSuccessEvent evento) {
        if (evento.getAuthentication().getPrincipal() instanceof CuentaUsuarioDetails detalles) {
            cuentaUsuarioRepository.findById(detalles.getCuentaUsuarioId()).ifPresent(c -> {
                c.setUltimoAccesoEn(Instant.now());
                cuentaUsuarioRepository.save(c);
            });
        }
    }
}
