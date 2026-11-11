package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.autenticacion.InicioSesionDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;
import com.aibnb.backend.application.dto.autenticacion.RespuestaAutenticacionDto;

public interface AuthService {
    RespuestaAutenticacionDto iniciarSesion(InicioSesionDto dto);
    CuentaUsuarioRespuestaDto obtenerCuenta(Long cuentaUsuarioId);
    CuentaUsuarioRespuestaDto registrarArrendador(RegistroArrendadorDto dto);
}