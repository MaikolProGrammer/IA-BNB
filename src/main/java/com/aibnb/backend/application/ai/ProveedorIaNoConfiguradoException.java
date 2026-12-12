package com.aibnb.backend.application.ai;

/** Falta la configuración (API key) del proveedor de IA. */
public class ProveedorIaNoConfiguradoException extends ProveedorIaException {

    public ProveedorIaNoConfiguradoException(String mensaje) {
        super(mensaje);
    }
}
