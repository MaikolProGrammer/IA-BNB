package com.aibnb.backend.presentation.config;

import com.aibnb.backend.infrastructure.security.CuentaUsuarioDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * Autenticación por formulario con sesión HTTP. El catálogo es público; la gestión de inmuebles
 * exige un usuario con rol ARRENDADOR. Los campos del formulario son los de Spring Security
 * por defecto: {@code username} (correo) y {@code password}.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http,
                                               CuentaUsuarioDetailsService detalles,
                                               @Value("${aibnb.seguridad.remember-me-clave}") String claveRememberMe) throws Exception {

        // tras el login vuelve a la página que se intentó abrir; si no hubo ninguna, al panel
        SavedRequestAwareAuthenticationSuccessHandler exito = new SavedRequestAwareAuthenticationSuccessHandler();
        exito.setDefaultTargetUrl("/arrendador/inmuebles");

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/explorar", "/comparar", "/login", "/register", "/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/publicaciones/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/asistente/mensajes", "/api/recomendaciones").permitAll()
                .requestMatchers("/js/**","/css/**","/images/**","/vendor/**","/favicon.ico").permitAll()
                .requestMatchers("/h2-console/**").permitAll() // solo desarrollo: H2 en memoria
                .requestMatchers("/arrendador/**", "/inmuebles/**").hasRole("ARRENDADOR")
                .anyRequest().denyAll())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(exito)
                .failureUrl("/login?error")
                .permitAll())
            .rememberMe(rm -> rm
                .key(claveRememberMe)
                .userDetailsService(detalles)
                .tokenValiditySeconds(14 * 24 * 60 * 60))
            .logout(logout -> logout
                // solo POST (con CSRF): un GET no debe poder cerrar la sesión de nadie
                .logoutRequestMatcher(PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/logout"))
                .logoutSuccessUrl("/login?logout")
                .deleteCookies("JSESSIONID", "remember-me")
                .invalidateHttpSession(true))
            // la consola H2 usa frames y no envía token CSRF
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))
            .sessionManagement(Customizer.withDefaults());

        return http.build();
    }
}
