package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.publicacion.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface PublicacionService {
    
    PublicacionRespuestaDto crear(Long cuentaUsuarioId, PublicacionCrearDto dto);
    
    PublicacionRespuestaDto actualizar(Long cuentaUsuarioId, Long publicacionId, PublicacionActualizarDto dto);
    
    PublicacionRespuestaDto obtenerPorIdYArrendador(Long cuentaUsuarioId, Long publicacionId);
    
    /** La publicación vigente de un inmueble propio, si tiene (vacío si no existe o es de otro arrendador). */
    java.util.Optional<PublicacionRespuestaDto> obtenerPorInmueble(Long cuentaUsuarioId, Long inmuebleId);

    Page<PublicacionRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable);
    
    void eliminar(Long cuentaUsuarioId, Long publicacionId);

    Page<PublicacionResumenDto> buscar(PublicacionFiltroDto filtro, Pageable pageable);

    List<PublicacionMapaDto> buscarParaMapa(PublicacionFiltroDto filtro);
    
    PublicacionDetalleDto obtenerDetallePublico(Long publicacionId);
}