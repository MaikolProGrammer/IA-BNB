package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.inmueble.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface InmuebleService {
    // CRUD Principal
    InmuebleRespuestaDto crear(Long cuentaUsuarioId, InmuebleCrearDto dto);
    Page<InmuebleRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable);
    InmuebleRespuestaDto obtenerPorId(Long inmuebleId); // Para el detalle (UC6)
    InmuebleRespuestaDto actualizar(Long cuentaUsuarioId, Long inmuebleId, InmuebleActualizarDto dto);
    void eliminar(Long cuentaUsuarioId, Long inmuebleId);
    
    // Gestión específica de Imágenes (UC9 - Ya que se gestionan por separado al actualizar)
    ImagenInmuebleRespuestaDto agregarImagen(Long cuentaUsuarioId, Long inmuebleId, ImagenInmuebleCrearDto dto);
    void actualizarImagen(Long cuentaUsuarioId, Long inmuebleId, Long imagenId, ImagenInmuebleActualizarDto dto);
    void eliminarImagen(Long cuentaUsuarioId, Long inmuebleId, Long imagenId);
}