package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import com.aibnb.backend.application.service.ComparacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ComparacionController {

    private final ComparacionService comparacionService;
    private final PublicacionRepository publicacionRepository;

    public ComparacionController(ComparacionService comparacionService, PublicacionRepository publicacionRepository) {
        this.comparacionService = comparacionService;
        this.publicacionRepository = publicacionRepository;
    }

    @GetMapping("/comparar")
    public String comparar(@RequestParam(required = false) List<Long> ids, Model model) {
        model.addAttribute("publicacionesDisponibles", publicacionRepository.findAll().stream()
                .filter(p -> p.getEstado() == EstadoPublicacion.PUBLICADA && p.getEliminadoEn() == null)
                .toList());
        model.addAttribute("idsSeleccionados", ids == null ? List.of() : ids);

        if (ids != null && !ids.isEmpty()) {
            try {
                List<InmuebleComparacionDto> comparacion = comparacionService.comparar(ids);
                model.addAttribute("inmuebles", comparacion);
            } catch (IllegalArgumentException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        return "comparacion/index";
    }
}
