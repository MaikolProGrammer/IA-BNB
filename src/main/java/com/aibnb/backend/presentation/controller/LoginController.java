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
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class LoginController {

    private final AuthService authService;
    private final CuentaUsuarioRepository cuentaUsuarioRepository;

    public LoginController(AuthService authService, CuentaUsuarioRepository cuentaUsuarioRepository) {
        this.authService = authService;
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
    }

    @GetMapping("/login")
    public String mostrarFormularioLogin(Model model) {
        model.addAttribute("inicioSesionDto", new InicioSesionDto("", ""));
        return "auth/login";
    }

    @PostMapping("/login")
    public String procesarLogin(
            @ModelAttribute("inicioSesionDto") InicioSesionDto dto,
            HttpSession session,
            Model model) {
        try {
            RespuestaAutenticacionDto respuesta = authService.iniciarSesion(dto);
            CuentaUsuario cuenta = cuentaUsuarioRepository.findByCorreo(dto.correo())
                    .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

            session.setAttribute("AUTH_TOKEN", respuesta.token());
            session.setAttribute("CUENTA_USUARIO_ID", cuenta.getId());
            session.setAttribute("AUTH_CORREO", cuenta.getCorreo());
            session.setAttribute("AUTH_ROL", cuenta.getRol() != null ? cuenta.getRol().getNombre() : "ARRENDADOR");

            return "redirect:/inmuebles/nuevo";
        } catch (RuntimeException ex) {
            model.addAttribute("error", "Credenciales inválidas. Verifica tu correo y contraseña e intenta nuevamente.");
            model.addAttribute("inicioSesionDto", new InicioSesionDto(dto.correo(), ""));
            return "auth/login";
        }
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login?logout=true";
    }
}