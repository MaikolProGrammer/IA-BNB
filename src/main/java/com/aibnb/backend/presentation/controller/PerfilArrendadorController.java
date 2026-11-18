package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.arrendador.ArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.service.ArrendadorService;
import com.aibnb.backend.application.service.CatalogoService;
import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetails;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorCrearDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * "Mi perfil" del arrendador. La ruta exige rol ARRENDADOR (SecurityConfig) y NO recibe ningún id:
 * el perfil siempre es el de la cuenta autenticada, por lo que es imposible editar el de otra persona.
 * La edición es parcial (PATCH): un parámetro ausente conserva el valor actual.
 */
@Controller
@RequestMapping("/arrendador/perfil")
public class PerfilArrendadorController {

    private static final Logger log = LoggerFactory.getLogger(PerfilArrendadorController.class);
    private static final Pattern DOCUMENTO = Pattern.compile("^[A-Za-z0-9]{5,30}$");
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEFONO = Pattern.compile("^[0-9+()\\-\\s]{7,20}$");

    private final ArrendadorService arrendadorService;
    private final CatalogoService catalogoService;

    public PerfilArrendadorController(ArrendadorService arrendadorService, CatalogoService catalogoService) {
        this.arrendadorService = arrendadorService;
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public String ver(@AuthenticationPrincipal CuentaUsuarioDetails usuario, Model model) {
        return mostrar(usuario, model, List.of());
    }

    @PostMapping
    public String actualizar(
            @RequestParam(value = "nombres", required = false) String nombres,
            @RequestParam(value = "apellidos", required = false) String apellidos,
            @RequestParam(value = "tipoDocumentoId", required = false) Long tipoDocumentoId,
            @RequestParam(value = "numeroDocumento", required = false) String numeroDocumento,
            @RequestParam(value = "urlFotoPerfil", required = false) String urlFotoPerfil,
            @RequestParam(value = "biografia", required = false) String biografia,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario,
            Model model) {

        List<String> errores = validar(nombres, apellidos, tipoDocumentoId, numeroDocumento, urlFotoPerfil,
                biografia);
        if (!errores.isEmpty()) {
            return mostrar(usuario, model, errores);
        }
        try {
            arrendadorService.actualizarPerfilPropio(usuario.getCuentaUsuarioId(), new ArrendadorActualizarDto(
                    tipoDocumentoId, recortar(numeroDocumento), recortar(nombres), recortar(apellidos),
                    recortar(urlFotoPerfil), recortar(biografia)));
            return "redirect:/arrendador/perfil?actualizado=true";
        } catch (RuntimeException ex) {
            log.warn("No se pudo actualizar el perfil de la cuenta {}", usuario.getCuentaUsuarioId(), ex);
            return mostrar(usuario, model, List.of("No pudimos guardar los cambios. Revisa los datos e inténtalo de nuevo."));
        }
    }

    private String mostrar(CuentaUsuarioDetails usuario, Model model, List<String> errores) {
        ArrendadorRespuestaDto perfil = arrendadorService.obtenerPerfilPropio(usuario.getCuentaUsuarioId());
        model.addAttribute("perfil", perfil);
        model.addAttribute("contactos", arrendadorService.listarContactosPropios(usuario.getCuentaUsuarioId()));
        model.addAttribute("tiposContacto", catalogoService.listarTiposContacto());
        model.addAttribute("correo", usuario.getUsername());
        model.addAttribute("tiposDocumento", catalogoService.listarTiposDocumento());
        model.addAttribute("errores", errores);
        return "arrendador/perfil";
    }

    /** Solo se valida lo que llega: lo ausente no se toca. Un campo presente pero vacío sí se rechaza si es obligatorio. */
    private List<String> validar(String nombres, String apellidos, Long tipoDoc, String numeroDoc, String foto,
                                 String bio) {
        List<String> e = new ArrayList<>();
        if (nombres != null && (nombres.isBlank() || nombres.trim().length() > 100))
            e.add("Ingresa tu nombre (máximo 100 caracteres).");
        if (apellidos != null && (apellidos.isBlank() || apellidos.trim().length() > 100))
            e.add("Ingresa tu apellido (máximo 100 caracteres).");
        if (numeroDoc != null && !DOCUMENTO.matcher(numeroDoc.trim()).matches())
            e.add("El número de documento debe tener entre 5 y 30 letras o números.");
        if (tipoDoc != null && catalogoService.listarTiposDocumento().stream().noneMatch(t -> t.id().equals(tipoDoc)))
            e.add("Selecciona un tipo de documento válido.");
        if (foto != null && !foto.isBlank()) {
            String f = foto.trim().toLowerCase();
            if (f.length() > 500 || !(f.startsWith("http://") || f.startsWith("https://")))
                e.add("La foto debe ser una URL http(s) de máximo 500 caracteres.");
        }
        if (bio != null && bio.trim().length() > 1000) e.add("La biografía admite máximo 1000 caracteres.");
        return e;
    }

    // ------------------------------------------------------------------ medios de contacto

    @PostMapping("/contactos")
    public String agregarContacto(
            @RequestParam("tipoContactoId") Long tipoContactoId,
            @RequestParam("valor") String valor,
            @RequestParam(value = "esPrincipal", defaultValue = "false") boolean esPrincipal,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario, Model model) {
        List<String> errores = validarContacto(tipoContactoId, valor);
        if (!errores.isEmpty()) return mostrar(usuario, model, errores);
        return conContacto(usuario, model, () -> arrendadorService.agregarContactoPropio(
                usuario.getCuentaUsuarioId(), new ContactoArrendadorCrearDto(tipoContactoId, valor.trim(), esPrincipal)));
    }

    /** Solo cambia lo que llega (PATCH). La pertenencia del contacto la verifica el servicio contra la cuenta. */
    @PostMapping("/contactos/{id}/actualizar")
    public String actualizarContacto(
            @PathVariable("id") Long contactoId,
            @RequestParam(value = "tipoContactoId", required = false) Long tipoContactoId,
            @RequestParam(value = "valor", required = false) String valor,
            @RequestParam(value = "esPrincipal", defaultValue = "false") boolean esPrincipal,
            @AuthenticationPrincipal CuentaUsuarioDetails usuario, Model model) {
        if (tipoContactoId != null || valor != null) {
            Long tipo = tipoContactoId != null ? tipoContactoId : tipoActual(usuario, contactoId);
            List<String> errores = validarContacto(tipo, valor != null ? valor : valorActual(usuario, contactoId));
            if (!errores.isEmpty()) return mostrar(usuario, model, errores);
        }
        return conContacto(usuario, model, () -> arrendadorService.actualizarContactoPropio(
                usuario.getCuentaUsuarioId(), contactoId,
                new ContactoArrendadorActualizarDto(tipoContactoId, recortar(valor), esPrincipal)));
    }

    @PostMapping("/contactos/{id}/eliminar")
    public String eliminarContacto(@PathVariable("id") Long contactoId,
                                   @AuthenticationPrincipal CuentaUsuarioDetails usuario, Model model) {
        return conContacto(usuario, model, () -> {
            arrendadorService.eliminarContactoPropio(usuario.getCuentaUsuarioId(), contactoId);
            return null;
        });
    }

    private String conContacto(CuentaUsuarioDetails usuario, Model model, java.util.function.Supplier<?> accion) {
        try {
            accion.get();
            return "redirect:/arrendador/perfil?contactoGuardado=true#contactos";
        } catch (RuntimeException ex) {
            log.warn("Contacto no modificado (cuenta {}): {}", usuario.getCuentaUsuarioId(), ex.getMessage());
            // un contacto ajeno es indistinguible de uno inexistente
            return mostrar(usuario, model, List.of(ex.getMessage()));
        }
    }

    private Long tipoActual(CuentaUsuarioDetails u, Long contactoId) {
        return arrendadorService.listarContactosPropios(u.getCuentaUsuarioId()).stream()
                .filter(c -> c.id().equals(contactoId)).map(c -> c.tipoContacto().id()).findFirst().orElse(null);
    }

    private String valorActual(CuentaUsuarioDetails u, Long contactoId) {
        return arrendadorService.listarContactosPropios(u.getCuentaUsuarioId()).stream()
                .filter(c -> c.id().equals(contactoId)).map(c -> c.valor()).findFirst().orElse("");
    }

    /** El formato del valor depende del tipo: correo para CORREO, teléfono para TELEFONO y WHATSAPP. */
    private List<String> validarContacto(Long tipoId, String valor) {
        List<String> e = new ArrayList<>();
        var tipo = tipoId == null ? null : catalogoService.listarTiposContacto().stream()
                .filter(t -> t.id().equals(tipoId)).findFirst().orElse(null);
        if (tipo == null) {
            e.add("Selecciona un tipo de contacto válido.");
            return e;
        }
        String v = valor == null ? "" : valor.trim();
        if ("CORREO".equals(tipo.codigo())) {
            if (v.length() > 255 || !CORREO.matcher(v).matches()) e.add("Ingresa un correo electrónico válido.");
        } else if (!TELEFONO.matcher(v).matches()) {
            e.add("El " + tipo.nombre().toLowerCase()
                    + " solo puede tener números, espacios, +, - y paréntesis (7 a 20 caracteres).");
        }
        return e;
    }

    private static String recortar(String s) {
        return s == null ? null : s.trim();
    }
}
