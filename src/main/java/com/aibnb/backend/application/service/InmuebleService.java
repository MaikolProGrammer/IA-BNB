package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.inmueble.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface InmuebleService {

    InmuebleRespuestaDto crear(Long cuentaUsuarioId, InmuebleCrearDto dto);
    Page<InmuebleRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable);
    InmuebleRespuestaDto obtenerPorId(Long inmuebleId); // Para el detalle (UC6)
    /** Igual que {@link #obtenerPorId} pero falla si el inmueble no pertenece a la cuenta indicada. */
    InmuebleRespuestaDto obtenerPropio(Long cuentaUsuarioId, Long inmuebleId);
    InmuebleRespuestaDto actualizar(Long cuentaUsuarioId, Long inmuebleId, InmuebleActualizarDto dto);
    void eliminar(Long cuentaUsuarioId, Long inmuebleId);
    
    
    ImagenInmuebleRespuestaDto agregarImagen(Long cuentaUsuarioId, Long inmuebleId, ImagenInmuebleCrearDto dto);
    void actualizarImagen(Long cuentaUsuarioId, Long inmuebleId, Long imagenId, ImagenInmuebleActualizarDto dto);
    void eliminarImagen(Long cuentaUsuarioId, Long inmuebleId, Long imagenId);
    /** Marca una imagen como portada y desmarca las demás del mismo inmueble. */
    void establecerPortada(Long cuentaUsuarioId, Long inmuebleId, Long imagenId);
}