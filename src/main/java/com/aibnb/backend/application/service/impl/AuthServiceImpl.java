package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;
import com.aibnb.backend.application.mapper.AuthMapper;
import com.aibnb.backend.application.service.ArrendadorService;
import com.aibnb.backend.application.service.AuthService;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import com.aibnb.backend.infrastructure.persistence.entity.Rol;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.RolRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final CuentaUsuarioRepository cuentaUsuarioRepository;
    private final AuthMapper authMapper;
    private final ArrendadorService arrendadorService;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;


    public AuthServiceImpl(
            CuentaUsuarioRepository cuentaUsuarioRepository,
            AuthMapper authMapper,
            ArrendadorService arrendadorService,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
        this.authMapper = authMapper;
        this.arrendadorService = arrendadorService;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public CuentaUsuarioRespuestaDto registrarArrendador(RegistroArrendadorDto dto) {

        // el correo se guarda en minúsculas: el login lo normaliza igual, así no hay cuentas "duplicadas" por mayúsculas
        String correo = dto.correo().trim().toLowerCase();

        if (cuentaUsuarioRepository.existsByCorreo(correo)) {
            throw new RuntimeException("El correo ya está registrado");
        }

        Rol rolArrendador = rolRepository.findByNombre("ARRENDADOR")
                .orElseThrow(() -> new RuntimeException("Rol ARRENDADOR no configurado en el sistema"));

        CuentaUsuario cuenta = new CuentaUsuario();
        cuenta.setCorreo(correo);
        cuenta.setHashContrasena(passwordEncoder.encode(dto.contrasena()));
        cuenta.setRol(rolArrendador);
        cuenta.setEstado(EstadoCuenta.ACTIVA);

        CuentaUsuario cuentaGuardada = cuentaUsuarioRepository.save(cuenta);

        
        arrendadorService.crearPerfil(cuentaGuardada.getId(), dto.perfil());

        
        return authMapper.aCuentaUsuarioRespuestaDto(cuentaGuardada);
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaUsuarioRespuestaDto obtenerCuenta(Long cuentaUsuarioId) {
        CuentaUsuario cuenta = cuentaUsuarioRepository.findById(cuentaUsuarioId)
                .orElseThrow(() -> new RuntimeException("Cuenta de usuario no encontrada"));

        return authMapper.aCuentaUsuarioRespuestaDto(cuenta);
    }

}