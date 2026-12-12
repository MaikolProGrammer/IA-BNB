package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.RecomendacionDto;
import com.aibnb.backend.application.service.RecomendacionService;
import java.util.List;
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
    public List<RecomendacionDto> recomendar(@RequestBody PreferenciasDto preferencias) {
        return recomendacionService.recomendar(preferencias, LIMITE);
    }
}
