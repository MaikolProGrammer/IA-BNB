package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.autenticacion.InicioSesionDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;
import com.aibnb.backend.application.dto.autenticacion.RespuestaAutenticacionDto;
import com.aibnb.backend.application.mapper.AuthMapper;
import com.aibnb.backend.application.service.ArrendadorService;
import com.aibnb.backend.application.service.AuthService;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import com.aibnb.backend.infrastructure.persistence.entity.Rol;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.RolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthServiceImpl implements AuthService {

    private final CuentaUsuarioRepository cuentaUsuarioRepository;
    private final AuthMapper authMapper;
    private final ArrendadorService arrendadorService;
    private final RolRepository rolRepository;
    private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwordEncoder =
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();


    public AuthServiceImpl(
            CuentaUsuarioRepository cuentaUsuarioRepository,
            AuthMapper authMapper,
            ArrendadorService arrendadorService,
            RolRepository rolRepository) {
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
        this.authMapper = authMapper;
        this.arrendadorService = arrendadorService;
        this.rolRepository = rolRepository;
    }

    @Override
    @Transactional
    public CuentaUsuarioRespuestaDto registrarArrendador(RegistroArrendadorDto dto) {

        if (cuentaUsuarioRepository.findByCorreo(dto.correo()).isPresent()) {
            throw new RuntimeException("El correo ya está registrado");
        }

        Rol rolArrendador = rolRepository.findByNombre("ARRENDADOR")
                .orElseThrow(() -> new RuntimeException("Rol ARRENDADOR no configurado en el sistema"));

        CuentaUsuario cuenta = new CuentaUsuario();
        cuenta.setCorreo(dto.correo());
        // TODO: Reemplazar por PasswordEncoder (BCrypt)
        cuenta.setHashContrasena(passwordEncoder.encode(dto.contrasena()));
        cuenta.setRol(rolArrendador);
        cuenta.setEstado(EstadoCuenta.ACTIVA);

        CuentaUsuario cuentaGuardada = cuentaUsuarioRepository.save(cuenta);

        
        arrendadorService.crearPerfil(cuentaGuardada.getId(), dto.perfil());

        
        return authMapper.aCuentaUsuarioRespuestaDto(cuentaGuardada);
    }

    @Override
    @Transactional
    public RespuestaAutenticacionDto iniciarSesion(InicioSesionDto dto) {
        CuentaUsuario cuenta = cuentaUsuarioRepository.findByCorreo(dto.correo())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        // TODO: Reemplazar por PasswordEncoder (BCrypt)
        String hashAlmacenado = cuenta.getHashContrasena();
        boolean coincide = hashAlmacenado != null && (hashAlmacenado.startsWith("$2")
            ? passwordEncoder.matches(dto.contrasena(), hashAlmacenado)
            : hashAlmacenado.equals(dto.contrasena()));
        if (!coincide) {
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