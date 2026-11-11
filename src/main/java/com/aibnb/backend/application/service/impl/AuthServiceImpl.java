package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.autenticacion.InicioSesionDto;
import com.aibnb.backend.application.dto.autenticacion.RespuestaAutenticacionDto;
import com.aibnb.backend.application.mapper.AuthMapper;
import com.aibnb.backend.application.service.AuthService;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthServiceImpl implements AuthService {

    private final CuentaUsuarioRepository cuentaUsuarioRepository;
    private final AuthMapper authMapper;

    public AuthServiceImpl(
            CuentaUsuarioRepository cuentaUsuarioRepository,
            AuthMapper authMapper) {
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
        this.authMapper = authMapper;
    }

    @Override
    @Transactional
    public RespuestaAutenticacionDto iniciarSesion(InicioSesionDto dto) {
        CuentaUsuario cuenta = cuentaUsuarioRepository.findByCorreo(dto.correo())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        // TODO: Reemplazar por PasswordEncoder (BCrypt)
        if (!cuenta.getHashContrasena().equals(dto.contrasena())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        if (cuenta.getEstado() != EstadoCuenta.ACTIVA) {
            throw new RuntimeException("La cuenta no está activa. Estado actual: " + cuenta.getEstado());
        }

        cuenta.setUltimoAccesoEn(Instant.now());
        cuentaUsuarioRepository.save(cuenta);

        // TODO: Reemplazar por generación de JWT real
        return new RespuestaAutenticacionDto("jwt-pendiente", 3600L);
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaUsuarioRespuestaDto obtenerCuenta(Long cuentaUsuarioId) {
        CuentaUsuario cuenta = cuentaUsuarioRepository.findById(cuentaUsuarioId)
                .orElseThrow(() -> new RuntimeException("Cuenta de usuario no encontrada"));
                
        return authMapper.aCuentaUsuarioRespuestaDto(cuenta);
    }
}