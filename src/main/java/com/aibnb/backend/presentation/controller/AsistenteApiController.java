package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.asistente.ConsultaAsistenteDto;
import com.aibnb.backend.application.dto.asistente.RespuestaAsistenteDto;
import com.aibnb.backend.application.service.AsistenteService;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API del asistente de IA (FR-07). La consulta se procesa de forma asíncrona (NFR-02): el hilo de
 * Tomcat queda libre mientras el proveedor responde. Los errores los traduce {@code ApiExceptionHandler}.
 */
@RestController
@RequestMapping("/api/asistente")
public class AsistenteApiController {

    private final AsistenteService asistenteService;
    private final Executor executor;

    public AsistenteApiController(AsistenteService asistenteService,
                                  @Qualifier("asistenteExecutor") Executor executor) {
        this.asistenteService = asistenteService;
        this.executor = executor;
    }

    @PostMapping("/mensajes")
    public CompletableFuture<RespuestaAsistenteDto> responder(@RequestBody ConsultaAsistenteDto consulta) {
        return CompletableFuture.supplyAsync(() -> asistenteService.responder(consulta), executor);
    }
}
