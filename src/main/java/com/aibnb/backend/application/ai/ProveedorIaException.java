package com.aibnb.backend.application.ai;

/** El proveedor de IA no pudo atender la solicitud; el mensaje es apto para mostrarse al usuario. */
public class ProveedorIaException extends RuntimeException {

    public ProveedorIaException(String mensaje) {
        super(mensaje);
    }

    public ProveedorIaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
