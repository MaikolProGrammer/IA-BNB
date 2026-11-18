package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.publicacion.PublicacionDetalleDto;
import com.aibnb.backend.application.service.PublicacionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/publicaciones")
public class PublicacionDetalleController {

    private final PublicacionService publicacionService;

    public PublicacionDetalleController(PublicacionService publicacionService) {
        this.publicacionService = publicacionService;
    }

    @GetMapping("/{id}")
    public String verDetallePublicacion(@PathVariable("id") Long publicacionId, Model model) {
        try {
            PublicacionDetalleDto detalle = publicacionService.obtenerDetallePublico(publicacionId);
            model.addAttribute("publicacion", detalle);
            return "publicaciones/detalle";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "redirect:/publicaciones?error=no-encontrada";
        }
    }
}