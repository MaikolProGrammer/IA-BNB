package com.aibnb.backend.application.dto.arrendador;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import java.time.Instant;

/** Perfil completo del arrendador autenticado. */
public record ArrendadorRespuestaDto(
        Long id,
        Long cuentaUsuarioId,
        CatalogoDto tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String urlFotoPerfil,
        String biografia,
        Instant creadoEn,
        Instant actualizadoEn) {
}
