package com.aibnb.backend.application.dto.asistente;

import com.aibnb.backend.application.ai.RolMensaje;

/** Un mensaje previo de la conversación, reenviado por el cliente. */
public record MensajeAsistenteDto(RolMensaje rol, String contenido) {
}
