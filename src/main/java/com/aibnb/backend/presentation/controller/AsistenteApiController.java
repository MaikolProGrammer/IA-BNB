package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.asistente.ConsultaAsistenteDto;
import com.aibnb.backend.application.dto.asistente.RespuestaAsistenteDto;
import com.aibnb.backend.application.service.AsistenteService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API del asistente de IA (FR-07); los errores los traduce {@code ApiExceptionHandler}. */
@RestController
@RequestMapping("/api/asistente")
public class AsistenteApiController {

    private final AsistenteService asistenteService;

    public AsistenteApiController(AsistenteService asistenteService) {
        this.asistenteService = asistenteService;
    }

    @PostMapping("/mensajes")
    public RespuestaAsistenteDto responder(@RequestBody ConsultaAsistenteDto consulta) {
        return asistenteService.responder(consulta);
    }
}
