package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorCrearDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;
import com.aibnb.backend.application.service.AuthService;
import com.aibnb.backend.application.service.CatalogoService;
import com.aibnb.backend.presentation.form.RegistroForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEFONO = Pattern.compile("^[0-9+()\\s-]{7,20}$");
    private static final Pattern DOCUMENTO = Pattern.compile("^[A-Za-z0-9]{5,30}$");

    private final AuthService authService;
    private final CatalogoService catalogoService;

    public AuthController(AuthService authService, CatalogoService catalogoService) {
        this.authService = authService;
        this.catalogoService = catalogoService;
    }

    /** Solo muestra el formulario; el POST /login lo procesa Spring Security (ver SecurityConfig). */
    @GetMapping("/login")
    public String login(Authentication autenticacion) {
        boolean yaAutenticado = autenticacion != null && autenticacion.isAuthenticated()
                && !(autenticacion instanceof AnonymousAuthenticationToken);
        return yaAutenticado ? "redirect:/arrendador/inmuebles" : "login"; // templates/login.html
    }

    @GetMapping("/register")
    public String registro(Model model) {
        model.addAttribute("form", RegistroForm.vacio());
        cargarCatalogos(model);
        return "register"; // templates/register.html
    }

    @PostMapping("/register")
    public String registrar(@ModelAttribute("form") RegistroForm form, Model model) {
        List<String> errores = validar(form);

        if (errores.isEmpty()) {
            try {
                authService.registrarArrendador(aDto(form));
                return "redirect:/login?registered";
            } catch (RuntimeException e) {
                // TODO: reemplazar por las excepciones correspondientes (ej. correo duplicado)
                if (e.getMessage() != null && e.getMessage().startsWith("El correo ya")) {
                    errores.add("Ese correo ya está registrado. Inicia sesión o usa otro correo.");
                } else {
                    log.error("Error registrando arrendador", e);
                    errores.add("No pudimos crear tu cuenta. Inténtalo de nuevo en unos minutos.");
                }
            }
        }

        model.addAttribute("errores", errores);
        cargarCatalogos(model);
        return "register";
    }

    private void cargarCatalogos(Model model) {
        model.addAttribute("tiposDocumento", catalogoService.listarTiposDocumento());
    }

    /** la validacion del servidor es la importante; la del navegador es solo comodidad. */
    private List<String> validar(RegistroForm f) {
        List<String> e = new ArrayList<>();
        if (vacio(f.nombres()) || f.nombres().trim().length() > 100) e.add("Ingresa tu nombre (máximo 100 caracteres).");
        if (vacio(f.apellidos()) || f.apellidos().trim().length() > 100) e.add("Ingresa tu apellido (máximo 100 caracteres).");
        if (vacio(f.correo()) || !CORREO.matcher(f.correo().trim()).matches()) e.add("Ingresa un correo electrónico válido.");
        if (f.tipoDocumentoId() == null) e.add("Selecciona el tipo de documento.");
        if (vacio(f.numeroDocumento()) || !DOCUMENTO.matcher(f.numeroDocumento().trim()).matches())
            e.add("El número de documento debe tener entre 5 y 30 letras o números.");
        if (!vacio(f.telefono()) && !TELEFONO.matcher(f.telefono().trim()).matches())
            e.add("El teléfono solo puede tener números, espacios, +, - y paréntesis.");

        String pass = f.contrasena();
        if (pass == null || pass.length() < 8 || !pass.matches(".*\\d.*") || !pass.matches(".*[^A-Za-z0-9].*"))
            e.add("La contraseña debe tener al menos 8 caracteres, un número y un símbolo.");
        else if (!pass.equals(f.confirmarContrasena())) e.add("Las contraseñas no coinciden.");

        if (!Boolean.TRUE.equals(f.aceptaTerminos())) e.add("Debes aceptar los términos y la política de privacidad.");
        return e;
    }

    private RegistroArrendadorDto aDto(RegistroForm f) {
        List<ContactoArrendadorCrearDto> contactos = new ArrayList<>();
        if (!vacio(f.telefono())) {
            catalogoService.listarTiposContacto().stream()
                    .filter(t -> "TELEFONO".equals(t.codigo()))
                    .findFirst()
                    .ifPresent(t -> contactos.add(new ContactoArrendadorCrearDto(t.id(), f.telefono().trim(), true)));
        }
        ArrendadorCrearDto perfil = new ArrendadorCrearDto(
                f.tipoDocumentoId(), f.numeroDocumento().trim(),
                f.nombres().trim(), f.apellidos().trim(), null, null, contactos);
        return new RegistroArrendadorDto(f.correo().trim().toLowerCase(), f.contrasena(), perfil);
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
