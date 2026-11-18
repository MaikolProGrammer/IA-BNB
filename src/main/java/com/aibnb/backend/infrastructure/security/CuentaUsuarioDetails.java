package com.aibnb.backend.infrastructure.security;

import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Usuario autenticado: expone el id de la cuenta para que los controladores no lo reciban por parámetro. */
public class CuentaUsuarioDetails implements UserDetails {

    private final Long cuentaUsuarioId;
    private final String correo;
    private final String hashContrasena;
    private final boolean activa;
    private final List<GrantedAuthority> autoridades;

    public CuentaUsuarioDetails(CuentaUsuario cuenta) {
        this.cuentaUsuarioId = cuenta.getId();
        this.correo = cuenta.getCorreo();
        this.hashContrasena = cuenta.getHashContrasena();
        this.activa = cuenta.getEstado() == EstadoCuenta.ACTIVA;
        this.autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + cuenta.getRol().getNombre()));
    }

    public Long getCuentaUsuarioId() {
        return cuentaUsuarioId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return autoridades;
    }

    @Override
    public String getPassword() {
        return hashContrasena;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    /** Una cuenta que no está ACTIVA no puede iniciar sesión (ni seguir con una sesión recordada). */
    @Override
    public boolean isEnabled() {
        return activa;
    }
}
