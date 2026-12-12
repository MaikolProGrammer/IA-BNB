package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import com.aibnb.backend.application.service.ComparacionService;
import com.aibnb.backend.application.service.PublicacionService;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ComparacionController {

    private final ComparacionService comparacionService;
    private final PublicacionService publicacionService;

    public ComparacionController(
            ComparacionService comparacionService,
            PublicacionService publicacionService) {
        this.comparacionService = comparacionService;
        this.publicacionService = publicacionService;
    }

    @GetMapping("/comparar")
    public String comparar(
            @RequestParam(required = false) List<Long> ids,
            Model model) {

        model.addAttribute(
                "publicacionesDisponibles",
                publicacionService.buscar(null, PageRequest.of(0, 1000)).getContent());

        model.addAttribute(
                "idsSeleccionados",
                ids == null ? List.of() : ids);

        if (ids != null && !ids.isEmpty()) {
            try {
                List<InmuebleComparacionDto> comparacion =
                        comparacionService.comparar(ids);
                model.addAttribute("inmuebles", comparacion);
            } catch (IllegalArgumentException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }

        return "comparacion/index";
    }
}