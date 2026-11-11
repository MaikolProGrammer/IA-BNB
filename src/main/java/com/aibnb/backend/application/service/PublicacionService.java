package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.publicacion.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PublicacionService {
    
    PublicacionRespuestaDto crear(Long cuentaUsuarioId, PublicacionCrearDto dto);
    
    PublicacionRespuestaDto actualizar(Long cuentaUsuarioId, Long publicacionId, PublicacionActualizarDto dto);
    
    PublicacionRespuestaDto obtenerPorIdYArrendador(Long cuentaUsuarioId, Long publicacionId);
    
    Page<PublicacionRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable);
    
    void eliminar(Long cuentaUsuarioId, Long publicacionId);

    Page<PublicacionResumenDto> buscar(PublicacionFiltroDto filtro, Pageable pageable);
    
    PublicacionDetalleDto obtenerDetallePublico(Long publicacionId);
}