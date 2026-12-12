package com.aibnb.backend.application.dto.asistente;

import java.util.Set;

/** Catálogo que se le da al asistente: el texto del contexto y las únicas imágenes que puede mostrar. */
public record ContextoCatalogoDto(String texto, Set<String> imagenes) {
}
