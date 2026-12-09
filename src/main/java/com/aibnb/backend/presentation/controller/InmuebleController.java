package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleCrearDto;
<<<<<<< HEAD
import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleRespuestaDto;
=======
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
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
<<<<<<< HEAD
import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Crear y editar inmuebles (y su publicación). Todas las rutas exigen rol ARRENDADOR (SecurityConfig) y,
 * además, cada operación sobre un inmueble existente se hace con el id de la cuenta autenticada: los
 * servicios solo encuentran inmuebles de ese arrendador, así que uno ajeno es indistinguible de uno
 * inexistente.
 */
=======
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
@Controller
@RequestMapping("/inmuebles")
public class InmuebleController {

<<<<<<< HEAD
    private static final Logger log = LoggerFactory.getLogger(InmuebleController.class);

    private static final String REDIRECT_PANEL = "redirect:/arrendador/inmuebles";
    private static final String REDIRECT_NO_ENCONTRADO = "redirect:/arrendador/inmuebles?error=no-encontrado";
    /** ELIMINADO no se elige desde el formulario: se elimina desde el panel. */
    private static final List<EstadoPublicacion> ESTADOS_ELEGIBLES =
            List.of(EstadoPublicacion.BORRADOR, EstadoPublicacion.PUBLICADA, EstadoPublicacion.PAUSADA);
    private static final Set<String> MONEDAS = Set.of("COP", "USD");

=======
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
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

<<<<<<< HEAD
    // ------------------------------------------------------------------ crear

    @GetMapping("/nuevo")
    public String mostrarFormularioCreacion(Model model) {
=======
    @GetMapping("/nuevo")
    public String mostrarFormularioCreacion(HttpSession session, Model model) {
        Long cuentaUsuarioId = (Long) session.getAttribute("CUENTA_USUARIO_ID");
        if (cuentaUsuarioId == null) {
            return "redirect:/auth/login";
        }
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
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
<<<<<<< HEAD
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            Model model) {

        Long cuentaUsuarioId = usuario.getCuentaUsuarioId();

        List<String> errores = new ArrayList<>(validarInmueble(direccion, latitud, longitud,
                maxHuespedes, habitaciones, camas, banos, areaM2));
        urlsImagenes = limpiar(urlsImagenes);
        urlsImagenes.forEach(u -> validarUrl(u, errores));
        if (crearPublicacion) {
            errores.addAll(validarPublicacion(tituloPublicacion, descripcionPublicacion, precioPorNoche,
                    moneda, estadoPublicacion));
        }
        if (!errores.isEmpty()) {
            return formularioCreacionConErrores(model, errores);
        }

        try {
            Set<Long> comodidadesSeguras = comodidadIds != null ? comodidadIds : Collections.emptySet();
            InmuebleRespuestaDto inmuebleCreado = inmuebleService.crear(cuentaUsuarioId, new InmuebleCrearDto(
                    tipoInmuebleId, municipioId, direccion.trim(), latitud, longitud,
                    maxHuespedes, habitaciones, camas, banos, areaM2,
                    comodidadesSeguras, construirListaImagenes(urlsImagenes)));

            if (crearPublicacion) {
                PublicacionRespuestaDto pub = publicacionService.crear(cuentaUsuarioId, new PublicacionCrearDto(
                        inmuebleCreado.id(), tituloPublicacion.trim(), descripcionPublicacion.trim(),
                        precioPorNoche, moneda));
                if (estadoPublicacion != null) {
                    publicacionService.actualizar(cuentaUsuarioId, pub.id(), new PublicacionActualizarDto(
                            tituloPublicacion.trim(), descripcionPublicacion.trim(), precioPorNoche, moneda,
                            estadoPublicacion));
                }
                return "redirect:/publicaciones/" + pub.id();
=======
            HttpSession session,
            Model model) {

        Long cuentaUsuarioId = (Long) session.getAttribute("CUENTA_USUARIO_ID");
        if (cuentaUsuarioId == null) {
            return "redirect:/auth/login";
        }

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
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
            }

            return "redirect:/inmuebles/" + inmuebleCreado.id() + "/editar?creado=true";
        } catch (RuntimeException ex) {
<<<<<<< HEAD
            log.warn("No se pudo crear el inmueble", ex);
            return formularioCreacionConErrores(model, List.of(ex.getMessage()));
        }
    }

    // ----------------------------------------------------------------- editar

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(
            @PathVariable("id") Long inmuebleId,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            Model model) {
        return prepararEdicion(usuario.getCuentaUsuarioId(), inmuebleId, model, List.of())
                ? "inmuebles/formulario"
                : REDIRECT_NO_ENCONTRADO;
    }

    /**
     * Edición parcial (semántica PATCH): solo se cambia lo que llega en la petición; todo parámetro ausente
     * conserva su valor actual. Un formulario HTML solo puede hacer POST, por eso es un POST que se comporta
     * como PATCH. Una excepción: las comodidades son checkboxes (un checkbox sin marcar no se envía), así que
     * se tocan solo si llega el marcador {@code _comodidades}.
     */
    @PostMapping("/{id}/editar")
    public String actualizarInmueble(
            @PathVariable("id") Long inmuebleId,
            @RequestParam(value = "tipoInmuebleId", required = false) Long tipoInmuebleId,
            @RequestParam(value = "municipioId", required = false) Long municipioId,
            @RequestParam(value = "direccion", required = false) String direccion,
            @RequestParam(value = "latitud", required = false) BigDecimal latitud,
            @RequestParam(value = "longitud", required = false) BigDecimal longitud,
            @RequestParam(value = "maxHuespedes", required = false) Integer maxHuespedes,
            @RequestParam(value = "habitaciones", required = false) Integer habitaciones,
            @RequestParam(value = "camas", required = false) Integer camas,
            @RequestParam(value = "banos", required = false) Integer banos,
            @RequestParam(value = "areaM2", required = false) BigDecimal areaM2,
            @RequestParam(value = "comodidadIds", required = false) Set<Long> comodidadIds,
            @RequestParam(value = "_comodidades", required = false) String marcadorComodidades,
            @RequestParam(value = "nuevaUrlImagen", required = false) String nuevaUrlImagen,
            @RequestParam(value = "nuevaImagenPortada", defaultValue = "false") boolean nuevaImagenPortada,
            // publicación (la que ya existe se toma del servidor, nunca de un id enviado por el formulario)
            @RequestParam(value = "publicar", defaultValue = "false") boolean publicar,
            @RequestParam(value = "tituloPublicacion", required = false) String titulo,
            @RequestParam(value = "descripcionPublicacion", required = false) String descripcion,
            @RequestParam(value = "precioPorNoche", required = false) BigDecimal precio,
            @RequestParam(value = "moneda", required = false) String moneda,
            @RequestParam(value = "estadoPublicacion", required = false) EstadoPublicacion estado,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            RedirectAttributes flash,
            Model model) {

        Long cuentaUsuarioId = usuario.getCuentaUsuarioId();

        // 1) Autorización explícita ANTES de leer o cambiar nada: el inmueble debe ser de esta cuenta
        InmuebleRespuestaDto actual;
        try {
            actual = inmuebleService.obtenerPropio(cuentaUsuarioId, inmuebleId);
        } catch (RuntimeException noPropio) {
            log.warn("Cuenta {} intentó editar el inmueble {} sin ser su dueña", cuentaUsuarioId, inmuebleId);
            return REDIRECT_NO_ENCONTRADO;
        }
        PublicacionRespuestaDto pubActual = publicacionService.obtenerPorInmueble(cuentaUsuarioId, inmuebleId)
                .orElse(null);

        // 2) PATCH: lo que no llega se queda como está (un valor igual al actual es perfectamente válido)
        Long tipoFinal = tipoInmuebleId != null ? tipoInmuebleId : actual.tipoInmueble().id();
        Long municipioFinal = municipioId != null ? municipioId : actual.municipio().id();
        String direccionFinal = direccion != null ? direccion : actual.direccion();
        BigDecimal latFinal = latitud != null ? latitud : actual.latitud();
        BigDecimal lngFinal = longitud != null ? longitud : actual.longitud();
        int huespedesFinal = maxHuespedes != null ? maxHuespedes : actual.maxHuespedes();
        int habitacionesFinal = habitaciones != null ? habitaciones : actual.habitaciones();
        int camasFinal = camas != null ? camas : actual.camas();
        int banosFinal = banos != null ? banos : actual.banos();
        BigDecimal areaFinal = areaM2 != null ? areaM2 : actual.areaM2();
        Set<Long> comodidadesFinal;
        if (comodidadIds != null || marcadorComodidades != null) {
            comodidadesFinal = comodidadIds != null ? comodidadIds : Collections.emptySet();
        } else {
            comodidadesFinal = null; // no se tocan
        }

        boolean tienePublicacion = pubActual != null;
        String tituloFinal = titulo != null ? titulo : (tienePublicacion ? pubActual.titulo() : null);
        String descripcionFinal = descripcion != null ? descripcion : (tienePublicacion ? pubActual.descripcion() : null);
        BigDecimal precioFinal = precio != null ? precio : (tienePublicacion ? pubActual.precioPorNoche() : null);
        String monedaFinal = moneda != null ? moneda : (tienePublicacion ? pubActual.moneda() : "COP");
        EstadoPublicacion estadoFinal = estado != null ? estado
                : (tienePublicacion ? pubActual.estado() : EstadoPublicacion.BORRADOR);

        // 3) Validación del resultado final antes de aplicar nada
        List<String> errores = new ArrayList<>(validarInmueble(direccionFinal, latFinal, lngFinal,
                huespedesFinal, habitacionesFinal, camasFinal, banosFinal, areaFinal));
        boolean hayNuevaImagen = nuevaUrlImagen != null && !nuevaUrlImagen.isBlank();
        if (hayNuevaImagen) {
            validarUrl(nuevaUrlImagen.trim(), errores);
        }
        if (tienePublicacion || publicar) {
            errores.addAll(validarPublicacion(tituloFinal, descripcionFinal, precioFinal, monedaFinal, estadoFinal));
        }
        if (!errores.isEmpty()) {
            return prepararEdicion(cuentaUsuarioId, inmuebleId, model, errores)
                    ? "inmuebles/formulario" : REDIRECT_NO_ENCONTRADO;
        }

        // 4) Aplicar
        try {
            InmuebleRespuestaDto actualizado = inmuebleService.actualizar(cuentaUsuarioId, inmuebleId,
                    new InmuebleActualizarDto(tipoFinal, municipioFinal, direccionFinal.trim(), latFinal, lngFinal,
                            huespedesFinal, habitacionesFinal, camasFinal, banosFinal, areaFinal, comodidadesFinal));

            if (hayNuevaImagen) {
                int siguiente = actualizado.imagenes().stream()
                        .mapToInt(ImagenInmuebleRespuestaDto::posicion).max().orElse(0) + 1;
                inmuebleService.agregarImagen(cuentaUsuarioId, inmuebleId,
                        new ImagenInmuebleCrearDto(nuevaUrlImagen.trim(), siguiente, nuevaImagenPortada));
            }

            if (tienePublicacion) {
                publicacionService.actualizar(cuentaUsuarioId, pubActual.id(), new PublicacionActualizarDto(
                        tituloFinal.trim(), descripcionFinal.trim(), precioFinal, monedaFinal, estadoFinal));
            } else if (publicar) {
                PublicacionRespuestaDto nueva = publicacionService.crear(cuentaUsuarioId, new PublicacionCrearDto(
                        inmuebleId, tituloFinal.trim(), descripcionFinal.trim(), precioFinal, monedaFinal));
                publicacionService.actualizar(cuentaUsuarioId, nueva.id(), new PublicacionActualizarDto(
                        tituloFinal.trim(), descripcionFinal.trim(), precioFinal, monedaFinal, estadoFinal));
=======
            cargarCatalogosEnModelo(model, null);
            model.addAttribute("modoEdicion", false);
            model.addAttribute("error", ex.getMessage());
            return "inmuebles/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEdicion(
            @PathVariable("id") Long inmuebleId,
            HttpSession session,
            Model model) {
        Long cuentaUsuarioId = (Long) session.getAttribute("CUENTA_USUARIO_ID");
        if (cuentaUsuarioId == null) {
            return "redirect:/auth/login";
        }

        InmuebleRespuestaDto inmueble = inmuebleService.obtenerPorId(inmuebleId);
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
            HttpSession session,
            Model model) {

        Long cuentaUsuarioId = (Long) session.getAttribute("CUENTA_USUARIO_ID");
        if (cuentaUsuarioId == null) {
            return "redirect:/auth/login";
        }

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
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
            }

            return "redirect:/inmuebles/" + inmuebleId + "/editar?actualizado=true";
        } catch (RuntimeException ex) {
<<<<<<< HEAD
            log.warn("No se pudo actualizar el inmueble {}", inmuebleId, ex);
            return prepararEdicion(cuentaUsuarioId, inmuebleId, model, List.of(ex.getMessage()))
                    ? "inmuebles/formulario" : REDIRECT_NO_ENCONTRADO;
        }
    }

    @PostMapping("/{id}/imagenes/{imagenId}/eliminar")
    public String eliminarImagen(@PathVariable("id") Long inmuebleId,
                                 @PathVariable Long imagenId,
                                 @AuthenticationPrincipal CuentaUsuarioDetails usuario,
                                 RedirectAttributes flash) {
        return operarImagen(inmuebleId, usuario, flash, "Imagen eliminada.",
                () -> inmuebleService.eliminarImagen(usuario.getCuentaUsuarioId(), inmuebleId, imagenId));
    }

    @PostMapping("/{id}/imagenes/{imagenId}/portada")
    public String establecerPortada(@PathVariable("id") Long inmuebleId,
                                    @PathVariable Long imagenId,
                                    @AuthenticationPrincipal CuentaUsuarioDetails usuario,
                                    RedirectAttributes flash) {
        return operarImagen(inmuebleId, usuario, flash, "Portada actualizada.",
                () -> inmuebleService.establecerPortada(usuario.getCuentaUsuarioId(), inmuebleId, imagenId));
    }

    // ------------------------------------------------------------- auxiliares

    private String operarImagen(Long inmuebleId, CuentaUsuarioDetails usuario, RedirectAttributes flash,
                                String mensajeOk, Runnable operacion) {
        try {
            operacion.run();
            flash.addFlashAttribute("mensaje", mensajeOk);
        } catch (RuntimeException ex) {
            log.warn("Operación de imagen rechazada (cuenta {}, inmueble {})",
                    usuario.getCuentaUsuarioId(), inmuebleId, ex);
            // si el inmueble no es suyo no se le dice nada más que "no encontrado"
            try {
                inmuebleService.obtenerPropio(usuario.getCuentaUsuarioId(), inmuebleId);
            } catch (RuntimeException noPropio) {
                return REDIRECT_NO_ENCONTRADO;
            }
            flash.addFlashAttribute("error", "No se pudo completar la operación sobre la imagen.");
        }
        return "redirect:/inmuebles/" + inmuebleId + "/editar";
    }

    /** Carga el formulario de edición; false si el inmueble no existe o no es de la cuenta. */
    private boolean prepararEdicion(Long cuentaUsuarioId, Long inmuebleId, Model model, List<String> errores) {
        InmuebleRespuestaDto inmueble;
        try {
            inmueble = inmuebleService.obtenerPropio(cuentaUsuarioId, inmuebleId);
        } catch (RuntimeException ex) {
            return false;
        }
        Long depId = inmueble.municipio() != null && inmueble.municipio().departamento() != null
                ? inmueble.municipio().departamento().id()
                : null;
        cargarCatalogosEnModelo(model, depId);

        Set<Long> comodidadesSeleccionadas = inmueble.comodidades() != null
                ? inmueble.comodidades().stream().map(CatalogoDto::id).collect(Collectors.toSet())
                : Collections.emptySet();
        List<ImagenInmuebleRespuestaDto> imagenes = inmueble.imagenes() == null ? List.of()
                : inmueble.imagenes().stream()
                        .sorted(Comparator.comparing(ImagenInmuebleRespuestaDto::posicion)).toList();

        model.addAttribute("modoEdicion", true);
        model.addAttribute("inmueble", inmueble);
        model.addAttribute("imagenes", imagenes);
        model.addAttribute("comodidadesSeleccionadas", comodidadesSeleccionadas);
        model.addAttribute("publicacion", publicacionService.obtenerPorInmueble(cuentaUsuarioId, inmuebleId).orElse(null));
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
        }
        return true;
    }

    private String formularioCreacionConErrores(Model model, List<String> errores) {
        cargarCatalogosEnModelo(model, null);
        model.addAttribute("modoEdicion", false);
        model.addAttribute("errores", errores);
        return "inmuebles/formulario";
    }

=======
            InmuebleRespuestaDto inmueble = inmuebleService.obtenerPorId(inmuebleId);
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

>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
    private void cargarCatalogosEnModelo(Model model, Long departamentoIdSeleccionado) {
        var departamentos = catalogoService.listarDepartamentos();
        model.addAttribute("departamentos", departamentos);
        model.addAttribute("tiposInmueble", catalogoService.listarTiposInmueble());
        model.addAttribute("comodidades", catalogoService.listarComodidades());
<<<<<<< HEAD
        model.addAttribute("estadosPublicacion", ESTADOS_ELEGIBLES);
=======
        model.addAttribute("estadosPublicacion", EstadoPublicacion.values());
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)

        if (departamentoIdSeleccionado != null) {
            model.addAttribute("municipios", catalogoService.listarMunicipiosPorDepartamento(departamentoIdSeleccionado));
        } else if (!departamentos.isEmpty()) {
            model.addAttribute("municipios", catalogoService.listarMunicipiosPorDepartamento(departamentos.get(0).id()));
        } else {
            model.addAttribute("municipios", Collections.emptyList());
        }
    }

<<<<<<< HEAD
    private List<ImagenInmuebleCrearDto> construirListaImagenes(List<String> urls) {
        List<ImagenInmuebleCrearDto> resultado = new ArrayList<>();
        int posicion = 1;
        for (String url : urls) {
            resultado.add(new ImagenInmuebleCrearDto(url, posicion, posicion == 1));
            posicion++;
        }
        return resultado;
    }

    private static List<String> limpiar(List<String> urls) {
        if (urls == null) return new ArrayList<>();
        return urls.stream().filter(u -> u != null && !u.isBlank()).map(String::trim)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // ------------------------------------------------------------ validación

    private static List<String> validarInmueble(String direccion, BigDecimal lat, BigDecimal lng,
                                                int maxHuespedes, int habitaciones, int camas, int banos,
                                                BigDecimal areaM2) {
        List<String> e = new ArrayList<>();
        if (direccion == null || direccion.isBlank() || direccion.trim().length() > 255)
            e.add("La dirección es obligatoria (máximo 255 caracteres).");
        // lat/lng/área son opcionales en la base de datos: si no hay valor (p. ej. inmuebles antiguos) se
        // conserva así; solo se valida lo que viene informado
        if (lat != null && lat.abs().compareTo(BigDecimal.valueOf(90)) > 0)
            e.add("La latitud debe estar entre -90 y 90.");
        if (lng != null && lng.abs().compareTo(BigDecimal.valueOf(180)) > 0)
            e.add("La longitud debe estar entre -180 y 180.");
        if (maxHuespedes < 1 || maxHuespedes > 100) e.add("Los huéspedes deben estar entre 1 y 100.");
        if (habitaciones < 1 || habitaciones > 100) e.add("Las habitaciones deben estar entre 1 y 100.");
        if (camas < 1 || camas > 100) e.add("Las camas deben estar entre 1 y 100.");
        if (banos < 1 || banos > 100) e.add("Los baños deben estar entre 1 y 100.");
        if (areaM2 != null && (areaM2.signum() <= 0 || areaM2.compareTo(BigDecimal.valueOf(1_000_000)) > 0))
            e.add("El área debe ser un número positivo.");
        return e;
    }

    private static List<String> validarPublicacion(String titulo, String descripcion, BigDecimal precio,
                                                   String moneda, EstadoPublicacion estado) {
        List<String> e = new ArrayList<>();
        if (titulo == null || titulo.isBlank() || titulo.trim().length() > 200)
            e.add("El título del anuncio es obligatorio (máximo 200 caracteres).");
        if (descripcion == null || descripcion.isBlank())
            e.add("La descripción del anuncio es obligatoria.");
        if (precio == null || precio.signum() <= 0 || precio.compareTo(new BigDecimal("999999999999")) > 0)
            e.add("El precio por noche debe ser mayor que cero.");
        if (moneda == null || !MONEDAS.contains(moneda)) e.add("La moneda debe ser COP o USD.");
        if (estado != null && !ESTADOS_ELEGIBLES.contains(estado)) e.add("Estado de publicación no permitido.");
        return e;
    }

    /** Solo http(s): evita guardar esquemas como javascript: o data: como imagen. */
    private static void validarUrl(String url, List<String> errores) {
        try {
            URI u = URI.create(url);
            boolean ok = u.getScheme() != null
                    && (u.getScheme().equalsIgnoreCase("http") || u.getScheme().equalsIgnoreCase("https"))
                    && u.getHost() != null && url.length() <= 500;
            if (!ok) errores.add("La URL de imagen debe empezar por http:// o https:// (máx. 500 caracteres): " + abreviar(url));
        } catch (IllegalArgumentException ex) {
            errores.add("La URL de imagen no es válida: " + abreviar(url));
        }
    }

    private static String abreviar(String s) {
        return s.length() > 40 ? s.substring(0, 40) + "…" : s;
    }
}
=======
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
>>>>>>> a874384 (Creado el archivo de cálculo de distancia.)
