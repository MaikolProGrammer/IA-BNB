package com.aibnb.backend.presentation.controller;

import com.aibnb.backend.application.dto.autenticacion.InicioSesionDto;
import com.aibnb.backend.application.dto.autenticacion.RespuestaAutenticacionDto;
import com.aibnb.backend.application.service.AuthService;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final AuthService authService;
    private final CuentaUsuarioRepository cuentaUsuarioRepository;

    public LoginController(AuthService authService, CuentaUsuarioRepository cuentaUsuarioRepository) {
        this.authService = authService;
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
    }

    @GetMapping({"/login", "/auth/login"})
    public String mostrarFormularioLogin(Model model) {
        model.addAttribute("inicioSesionDto", new InicioSesionDto("", ""));
        return "auth/login";
    }

    @PostMapping({"/login", "/auth/login"})
    public String procesarLogin(
            @RequestParam("correo") String correo,
            @RequestParam("contrasena") String contrasena,
            HttpSession session,
            Model model) {
        try {
            InicioSesionDto dto = new InicioSesionDto(correo, contrasena);
            RespuestaAutenticacionDto respuesta = authService.iniciarSesion(dto);
            CuentaUsuario cuenta = cuentaUsuarioRepository.findByCorreo(correo)
                    .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

            session.setAttribute("AUTH_TOKEN", respuesta.token());
            session.setAttribute("CUENTA_USUARIO_ID", cuenta.getId());
            session.setAttribute("AUTH_CORREO", cuenta.getCorreo());
            session.setAttribute("AUTH_ROL", cuenta.getRol() != null ? cuenta.getRol().getNombre() : "ARRENDADOR");

            return "redirect:/inmuebles/nuevo";
        } catch (RuntimeException ex) {
            model.addAttribute("error", "Credenciales inválidas. Verifica tu correo y contraseña e intenta nuevamente.");
            model.addAttribute("inicioSesionDto", new InicioSesionDto(correo, ""));
            return "auth/login";
        }
    }

    @RequestMapping(value = {"/logout", "/auth/logout"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}