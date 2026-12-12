package com.aibnb.backend.application.ai;

/**
 * Puerto de negocio hacia un modelo de lenguaje. El resto de la aplicación depende solo de esta
 * interfaz; cada proveedor concreto (hoy OpenRouter, en {@code infrastructure.ai}) la implementa.
 *
 * @throws ProveedorIaNoConfiguradoException si el proveedor no tiene las credenciales necesarias
 * @throws ProveedorIaException              si el proveedor falla, rechaza la solicitud o no responde
 */
public interface ProveedorIa {

    RespuestaIa completar(SolicitudIa solicitud);
}
