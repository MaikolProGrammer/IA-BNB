package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleRespuestaDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionActualizarDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionRespuestaDto;
import com.aibnb.backend.application.service.InmuebleService;
import com.aibnb.backend.application.service.PublicacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Gestión de inmuebles del arrendador.
 *
 * TODO: configurar spring security para obtener la autenticación del usuario. cuando haya sesión, solo hay que
 * cambiar {@link #arrendadorActual(Long)} para leerlo del usuario autenticado.
 */
@Controller
@RequestMapping("/arrendador/inmuebles")
public class ArrendadorInmueblesController {

    private static final Logger log = LoggerFactory.getLogger(ArrendadorInmueblesController.class);
    private static final int TAMANO_PAGINA = 8;
    private static final Set<EstadoPublicacion> ESTADOS_PERMITIDOS =
            Set.of(EstadoPublicacion.PUBLICADA, EstadoPublicacion.PAUSADA);

    private final PublicacionService publicacionService;
    private final InmuebleService inmuebleService;

    public ArrendadorInmueblesController(PublicacionService publicacionService, InmuebleService inmuebleService) {
        this.publicacionService = publicacionService;
        this.inmuebleService = inmuebleService;
    }

    /** Fila de la tabla: publicación + datos de su inmueble. */
    public record Fila(Long publicacionId, String titulo, String tipo, String ubicacion, String direccion,
                       BigDecimal precio, String moneda, EstadoPublicacion estado, String urlPortada) {
    }

    @GetMapping
    public String listar(@RequestParam Long arrendadorId,
                         @RequestParam(required = false) String q,
                         @RequestParam(required = false) String estado,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {

        Long id = arrendadorActual(arrendadorId);

        // se traen hasta 1000 entradas. podría añadirse un filtro para este get
        List<PublicacionRespuestaDto> todas = publicacionService
                .listarPorArrendador(id, PageRequest.of(0, 1000)).getContent();

        EstadoPublicacion filtroEstado = parsearEstado(estado);
        String texto = q == null ? "" : q.trim().toLowerCase();

        List<PublicacionRespuestaDto> filtradas = todas.stream()
                .filter(p -> filtroEstado == null || p.estado() == filtroEstado)
                .filter(p -> texto.isEmpty() || p.titulo().toLowerCase().contains(texto))
                .sorted(Comparator.comparing(PublicacionRespuestaDto::creadoEn,
                        Comparator.nullsLast(Comparator.<Instant>reverseOrder())))
                .toList();

        int totalPaginas = Math.max(1, (int) Math.ceil(filtradas.size() / (double) TAMANO_PAGINA));
        int pagina = Math.min(Math.max(page, 0), totalPaginas - 1);
        int desde = pagina * TAMANO_PAGINA;
        int hasta = Math.min(desde + TAMANO_PAGINA, filtradas.size());

        List<Fila> filas = filtradas.subList(desde, hasta).stream().map(this::aFila).toList();

        model.addAttribute("arrendadorId", id);
        model.addAttribute("filas", filas);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("estado", estado == null ? "" : estado);
        model.addAttribute("page", pagina);
        model.addAttribute("totalPaginas", totalPaginas);
        model.addAttribute("totalFiltrado", filtradas.size());
        model.addAttribute("desde", filtradas.isEmpty() ? 0 : desde + 1);
        model.addAttribute("hasta", hasta);
        model.addAttribute("total", todas.size());
        model.addAttribute("publicados", contar(todas, EstadoPublicacion.PUBLICADA));
        model.addAttribute("pausados", contar(todas, EstadoPublicacion.PAUSADA));
        model.addAttribute("borradores", contar(todas, EstadoPublicacion.BORRADOR));
        return "arrendador/inmuebles";
    }

    @PostMapping("/{publicacionId}/estado")
    public String cambiarEstado(@PathVariable Long publicacionId,
                                @RequestParam Long arrendadorId,
                                @RequestParam String nuevoEstado,
                                RedirectAttributes flash) {
        Long id = arrendadorActual(arrendadorId);
        try {
            EstadoPublicacion nuevo = EstadoPublicacion.valueOf(nuevoEstado);
            if (!ESTADOS_PERMITIDOS.contains(nuevo)) {
                throw new IllegalArgumentException("Estado no permitido: " + nuevoEstado);
            }
            PublicacionRespuestaDto actual = publicacionService.obtenerPorIdYArrendador(id, publicacionId);
            publicacionService.actualizar(id, publicacionId, new PublicacionActualizarDto(
                    actual.titulo(), actual.descripcion(), actual.precioPorNoche(), actual.moneda(), nuevo));
            flash.addFlashAttribute("mensaje", nuevo == EstadoPublicacion.PUBLICADA
                    ? "Publicación activada." : "Publicación pausada.");
        } catch (RuntimeException e) {
            log.warn("No se pudo cambiar el estado de la publicación {}", publicacionId, e);
            flash.addFlashAttribute("error", "No se pudo cambiar el estado de la publicación.");
        }
        return "redirect:/arrendador/inmuebles?arrendadorId=" + id;
    }

    @PostMapping("/{publicacionId}/eliminar")
    public String eliminar(@PathVariable Long publicacionId,
                           @RequestParam Long arrendadorId,
                           RedirectAttributes flash) {
        Long id = arrendadorActual(arrendadorId);
        try {
            publicacionService.eliminar(id, publicacionId);
            flash.addFlashAttribute("mensaje", "Publicación eliminada.");
        } catch (RuntimeException e) {
            log.warn("No se pudo eliminar la publicación {}", publicacionId, e);
            flash.addFlashAttribute("error", "No se pudo eliminar la publicación.");
        }
        return "redirect:/arrendador/inmuebles?arrendadorId=" + id;
    }

    // TODO: reemplazar por la autenticacion del usuario (spring security)
    private Long arrendadorActual(Long arrendadorIdParam) {
        return arrendadorIdParam;
    }

    private Fila aFila(PublicacionRespuestaDto p) {
        InmuebleRespuestaDto inm = inmuebleService.obtenerPorId(p.inmuebleId());
        String portada = inm.imagenes().stream()
                .sorted(Comparator.comparing(ImagenInmuebleRespuestaDto::esPortada).reversed()
                        .thenComparingInt(ImagenInmuebleRespuestaDto::posicion))
                .map(ImagenInmuebleRespuestaDto::url)
                .findFirst().orElse(null);
        String ubicacion = inm.municipio().nombre() + ", " + inm.municipio().departamento().nombre();
        return new Fila(p.id(), p.titulo(), inm.tipoInmueble().nombre(), ubicacion, inm.direccion(),
                p.precioPorNoche(), p.moneda(), p.estado(), portada);
    }

    private static long contar(List<PublicacionRespuestaDto> lista, EstadoPublicacion e) {
        return lista.stream().filter(p -> p.estado() == e).count();
    }

    private static EstadoPublicacion parsearEstado(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return EstadoPublicacion.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
