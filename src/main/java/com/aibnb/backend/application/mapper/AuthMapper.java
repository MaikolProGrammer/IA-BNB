package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.catalogo.RolDto;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.Rol;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public RolDto aRolDto(Rol entidad) {
        if (entidad == null) {
            return null;
        }
        return new RolDto(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getDescripcion()
        );
    }

    public CuentaUsuarioRespuestaDto aCuentaUsuarioRespuestaDto(CuentaUsuario entidad) {
        if (entidad == null) {
            return null;
        }
        return new CuentaUsuarioRespuestaDto(
                entidad.getId(),
                entidad.getCorreo(),
                aRolDto(entidad.getRol()),
                entidad.getEstado(),
                entidad.getUltimoAccesoEn(),
                entidad.getCreadoEn()
        );
    }
}