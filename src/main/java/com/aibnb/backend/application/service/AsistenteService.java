package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.asistente.ConsultaAsistenteDto;
import com.aibnb.backend.application.dto.asistente.RespuestaAsistenteDto;

/** Asistente de lenguaje natural (FR-07) que responde sobre los inmuebles publicados. */
public interface AsistenteService {

    /**
     * @throws IllegalArgumentException                                        si la consulta es inválida
     * @throws com.aibnb.backend.application.ai.ProveedorIaNoConfiguradoException si falta la API key
     * @throws com.aibnb.backend.application.ai.ProveedorIaException              si el proveedor falla
     */
    RespuestaAsistenteDto responder(ConsultaAsistenteDto consulta);
}
