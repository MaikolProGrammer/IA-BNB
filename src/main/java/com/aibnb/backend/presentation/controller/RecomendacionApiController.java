package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.ResultadoRecomendacionDto;
import com.aibnb.backend.application.service.RecomendacionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API del motor de coincidencia (FR-05). */
@RestController
@RequestMapping("/api/recomendaciones")
public class RecomendacionApiController {

    private static final int LIMITE = 12;

    private final RecomendacionService recomendacionService;

    public RecomendacionApiController(RecomendacionService recomendacionService) {
        this.recomendacionService = recomendacionService;
    }

    @PostMapping
    public ResultadoRecomendacionDto recomendar(@RequestBody PreferenciasDto preferencias) {
        return recomendacionService.buscarCoincidencias(preferencias, LIMITE);
    }
}
