package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;

/** Alta y consulta de cuentas. El inicio de sesión lo gestiona Spring Security. */
public interface AuthService {
    CuentaUsuarioRespuestaDto obtenerCuenta(Long cuentaUsuarioId);
    CuentaUsuarioRespuestaDto registrarArrendador(RegistroArrendadorDto dto);
}
