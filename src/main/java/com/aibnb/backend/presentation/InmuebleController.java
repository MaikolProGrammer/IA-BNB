package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleActualizarDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionActualizarDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionCrearDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionRespuestaDto;
import com.aibnb.backend.application.service.CatalogoService;
import com.aibnb.backend.application.service.InmuebleService;
import com.aibnb.backend.application.service.PublicacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/inmuebles")
public class InmuebleController {

    private final InmuebleService inmuebleService;
    private final PublicacionService publicacionService;
    private final CatalogoService catalogoService;

    public InmuebleController(
            InmuebleService inmuebleService,
            PublicacionService publicacionService,
            CatalogoService catalogoService) {
        this.inmuebleService = inmuebleService;
        this.publicacionService = publicacionService;
        this.catalogoService = catalogoService;
    }

    @GetMapping("/municipios")
    @ResponseBody
    public List<MunicipioDto> listarMunicipiosPorDepartamento(@RequestParam("departamentoId") Long departamentoId) {
        return catalogoService.listarMunicipiosPorDepartamento(departamentoId);
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioCreacion(@AuthenticationPrincipal CuentaUsuarioDetails usuario, Model model) {
        Long cuentaUsuarioId = usuario.getCuentaUsuarioId();
        cargarCatalogosEnModelo(model, null);
        model.addAttribute("modoEdicion", false);
        return "inmuebles/formulario";
    }

    @PostMapping("/nuevo")
    public String crearInmuebleYPublicacion(
            @RequestParam("tipoInmuebleId") Long tipoInmuebleId,
            @RequestParam("municipioId") Long municipioId,
            @RequestParam("direccion") String direccion,
            @RequestParam("latitud") BigDecimal latitud,
            @RequestParam("longitud") BigDecimal longitud,
            @RequestParam("maxHuespedes") int maxHuespedes,
            @RequestParam("habitaciones") int habitaciones,
            @RequestParam("camas") int camas,
            @RequestParam("banos") int banos,
            @RequestParam("areaM2") BigDecimal areaM2,
            @RequestParam(value = "comodidadIds", required = false) Set<Long> comodidadIds,
            @RequestParam(value = "urlsImagenes", required = false) List<String> urlsImagenes,
            @RequestParam(value = "crearPublicacion", defaultValue = "false") boolean crearPublicacion,
            @RequestParam(value = "tituloPublicacion", required = false) String tituloPublicacion,
            @RequestParam(value = "descripcionPublicacion", required = false) String descripcionPublicacion,
            @RequestParam(value = "precioPorNoche", required = false) BigDecimal precioPorNoche,
            @RequestParam(value = "moneda", defaultValue = "COP") String moneda,
            @RequestParam(value = "estadoPublicacion", required = false) EstadoPublicacion estadoPublicacion,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            Model model) {

        Long cuentaUsuarioId = usuario.getCuentaUsuarioId();

        try {
            List<ImagenInmuebleCrearDto> imagenesDto = construirListaImagenes(urlsImagenes);
            Set<Long> comodidadesSeguras = comodidadIds != null ? comodidadIds : Collections.emptySet();

            InmuebleCrearDto inmuebleCrearDto = new InmuebleCrearDto(
                    tipoInmuebleId,
                    municipioId,
                    direccion,
                    latitud,
                    longitud,
                    maxHuespedes,
                    habitaciones,
                    camas,
                    banos,
                    areaM2,
                    comodidadesSeguras,
                    imagenesDto
            );

            InmuebleRespuestaDto inmuebleCreado = inmuebleService.crear(cuentaUsuarioId, inmuebleCrearDto);

            if (crearPublicacion && tituloPublicacion != null && !tituloPublicacion.isBlank() && precioPorNoche != null) {
                PublicacionCrearDto pubCrearDto = new PublicacionCrearDto(
                        inmuebleCreado.id(),
                        tituloPublicacion,
                        descripcionPublicacion,
                        precioPorNoche,
                        moneda
                );
                PublicacionRespuestaDto pubCreada = publicacionService.crear(cuentaUsuarioId, pubCrearDto);

                if (estadoPublicacion != null) {
                    PublicacionActualizarDto pubActualizarDto = new PublicacionActualizarDto(
                            tituloPublicacion,
                            descripcionPublicacion,
                            precioPorNoche,
                            moneda,
                            estadoPublicacion
                    );
                    publicacionService.actualizar(cuentaUsuarioId, pubCreada.id(), pubActualizarDto);
                }
                return "redirect:/publicaciones/" + pubCreada.id();
            }

            return "redirect:/inmuebles/" + inmuebleCreado.id() + "/editar?creado=true";
        } catch (RuntimeException ex) {
            cargarCatalogosEnModelo(model, null);
            model.addAttribute("modoEdicion", false);
            model.addAttribute("error", ex.getMessage());
            return "inmuebles/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(
            @PathVariable("id") Long inmuebleId,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            Model model) {
        Long cuentaUsuarioId = usuario.getCuentaUsuarioId();

        InmuebleRespuestaDto inmueble;
        try {
            inmueble = inmuebleService.obtenerPropio(cuentaUsuarioId, inmuebleId);
        } catch (RuntimeException ex) {
            // no existe o es de otro arrendador: se responde igual para no revelar cuáles ids existen
            return "redirect:/arrendador/inmuebles?error=no-encontrado";
        }
        Long depId = inmueble.municipio() != null && inmueble.municipio().departamento() != null
                ? inmueble.municipio().departamento().id()
                : null;

        cargarCatalogosEnModelo(model, depId);
        Set<Long> comodidadesSeleccionadas = inmueble.comodidades() != null
                ? inmueble.comodidades().stream().map(CatalogoDto::id).collect(Collectors.toSet())
                : Collections.emptySet();

        model.addAttribute("modoEdicion", true);
        model.addAttribute("inmueble", inmueble);
        model.addAttribute("comodidadesSeleccionadas", comodidadesSeleccionadas);
        return "inmuebles/formulario";
    }

    @PostMapping("/{id}/editar")
    public String actualizarInmueble(
            @PathVariable("id") Long inmuebleId,
            @RequestParam("tipoInmuebleId") Long tipoInmuebleId,
            @RequestParam("municipioId") Long municipioId,
            @RequestParam("direccion") String direccion,
            @RequestParam("latitud") BigDecimal latitud,
            @RequestParam("longitud") BigDecimal longitud,
            @RequestParam("maxHuespedes") int maxHuespedes,
            @RequestParam("habitaciones") int habitaciones,
            @RequestParam("camas") int camas,
            @RequestParam("banos") int banos,
            @RequestParam("areaM2") BigDecimal areaM2,
            @RequestParam(value = "comodidadIds", required = false) Set<Long> comodidadIds,
            @RequestParam(value = "nuevaUrlImagen", required = false) String nuevaUrlImagen,
            @RequestParam(value = "nuevaImagenPortada", defaultValue = "false") boolean nuevaImagenPortada,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            Model model) {

        Long cuentaUsuarioId = usuario.getCuentaUsuarioId();

        try {
            Set<Long> comodidadesSeguras = comodidadIds != null ? comodidadIds : Collections.emptySet();
            InmuebleActualizarDto actualizarDto = new InmuebleActualizarDto(
                    tipoInmuebleId,
                    municipioId,
                    direccion,
                    latitud,
                    longitud,
                    maxHuespedes,
                    habitaciones,
                    camas,
                    banos,
                    areaM2,
                    comodidadesSeguras
            );
            InmuebleRespuestaDto actualizado = inmuebleService.actualizar(cuentaUsuarioId, inmuebleId, actualizarDto);

            if (nuevaUrlImagen != null && !nuevaUrlImagen.isBlank()) {
                int siguientePosicion = actualizado.imagenes() != null ? actualizado.imagenes().size() + 1 : 1;
                inmuebleService.agregarImagen(
                        cuentaUsuarioId,
                        inmuebleId,
                        new ImagenInmuebleCrearDto(nuevaUrlImagen.trim(), siguientePosicion, nuevaImagenPortada)
                );
            }

            return "redirect:/inmuebles/" + inmuebleId + "/editar?actualizado=true";
        } catch (RuntimeException ex) {
            InmuebleRespuestaDto inmueble;
            try {
                inmueble = inmuebleService.obtenerPropio(cuentaUsuarioId, inmuebleId);
            } catch (RuntimeException noPropio) {
                return "redirect:/arrendador/inmuebles?error=no-encontrado";
            }
            Long depId = inmueble.municipio() != null && inmueble.municipio().departamento() != null
                    ? inmueble.municipio().departamento().id()
                    : null;
            cargarCatalogosEnModelo(model, depId);
            model.addAttribute("modoEdicion", true);
            model.addAttribute("inmueble", inmueble);
            model.addAttribute("error", ex.getMessage());
            return "inmuebles/formulario";
        }
    }

    private void cargarCatalogosEnModelo(Model model, Long departamentoIdSeleccionado) {
        var departamentos = catalogoService.listarDepartamentos();
        model.addAttribute("departamentos", departamentos);
        model.addAttribute("tiposInmueble", catalogoService.listarTiposInmueble());
        model.addAttribute("comodidades", catalogoService.listarComodidades());
        model.addAttribute("estadosPublicacion", EstadoPublicacion.values());

        if (departamentoIdSeleccionado != null) {
            model.addAttribute("municipios", catalogoService.listarMunicipiosPorDepartamento(departamentoIdSeleccionado));
        } else if (!departamentos.isEmpty()) {
            model.addAttribute("municipios", catalogoService.listarMunicipiosPorDepartamento(departamentos.get(0).id()));
        } else {
            model.addAttribute("municipios", Collections.emptyList());
        }
    }

    private List<ImagenInmuebleCrearDto> construirListaImagenes(List<String> urlsImagenes) {
        List<ImagenInmuebleCrearDto> resultado = new ArrayList<>();
        if (urlsImagenes == null) {
            return resultado;
        }
        int posicion = 1;
        for (String url : urlsImagenes) {
            if (url != null && !url.isBlank()) {
                resultado.add(new ImagenInmuebleCrearDto(url.trim(), posicion, posicion == 1));
                posicion++;
            }
        }
        return resultado;
    }
}