package com.aibnb.backend.application.ai;

import java.util.List;

/** Lo que el negocio le pide al proveedor de IA: una instrucción de sistema y la conversación. */
public record SolicitudIa(String instruccionSistema, List<MensajeIa> mensajes) {
}
