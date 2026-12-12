package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.publicacion.PublicacionFiltroDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionResumenDto;
import com.aibnb.backend.application.service.CatalogoService;
import com.aibnb.backend.application.service.PublicacionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.aibnb.backend.application.dto.publicacion.PublicacionMapaDto;

import java.util.List;

/** pantalla publica: explorar publicaciones, accesible aun sin una sesion iniciada */
@Controller
public class ExplorarController {

    private static final int TAMANO_PAGINA = 9;

    private final PublicacionService publicacionService;
    private final CatalogoService catalogoService;

    public ExplorarController(PublicacionService publicacionService, CatalogoService catalogoService) {
        this.publicacionService = publicacionService;
        this.catalogoService = catalogoService;
    }

    @GetMapping({"/", "/explorar"})
    public String explorar(@ModelAttribute("filtro") PublicacionFiltroDto filtro,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {

        Page<PublicacionResumenDto> resultados =
                publicacionService.buscar(filtro, PageRequest.of(Math.max(page, 0), TAMANO_PAGINA));

        List<PublicacionMapaDto> publicacionesMapa =
                publicacionService.buscarParaMapa(filtro);

        model.addAttribute("resultados", resultados);
        model.addAttribute("publicacionesMapa", publicacionesMapa);
        model.addAttribute("departamentos", catalogoService.listarDepartamentos());
        model.addAttribute("municipios", filtro.departamentoId() == null
                ? List.of()
                : catalogoService.listarMunicipiosPorDepartamento(filtro.departamentoId()));
        model.addAttribute("tiposInmueble", catalogoService.listarTiposInmueble());
        model.addAttribute("comodidades", catalogoService.listarComodidades());

        // query actual sin "page", para que los enlaces de paginacion conserven los filtros.
        String query = ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page").build().getQuery();
        model.addAttribute("qs", query == null ? "" : query + "&");

        return "explorar";
    }
}
