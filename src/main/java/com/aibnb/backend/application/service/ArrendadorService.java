package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.arrendador.ArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;

public interface ArrendadorService {

    ArrendadorRespuestaDto crearPerfil(Long cuentaUsuarioId, ArrendadorCrearDto dto);
    
    ArrendadorRespuestaDto actualizarPerfil(Long id, ArrendadorActualizarDto dto);

    ArrendadorRespuestaDto obtenerPerfilCompleto(Long id);
    
    ArrendadorResumenDto obtenerPerfilPublico(Long id);
}