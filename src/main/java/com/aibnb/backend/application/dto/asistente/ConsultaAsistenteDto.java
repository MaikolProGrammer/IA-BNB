package com.aibnb.backend.application.dto.asistente;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import java.util.List;

/**
 * Pregunta al asistente. {@code historial} son los turnos anteriores; {@code preferencias} (opcional)
 * hace que el asistente vea primero los inmuebles que mejor coinciden; {@code publicacionId}
 * (opcional) acota la conversación a un solo inmueble.
 */
public record ConsultaAsistenteDto(
        String mensaje,
        List<MensajeAsistenteDto> historial,
        PreferenciasDto preferencias,
        Long publicacionId) {
}
