package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import org.springframework.stereotype.Component;

@Component
public class ArrendadorMapper {

    public Arrendador toEntity(ArrendadorCrearDto dto) {
        Arrendador entidad = new Arrendador();
        entidad.setNumeroDocumento(dto.numeroDocumento());
        entidad.setNombres(dto.nombres());
        entidad.setApellidos(dto.apellidos());
        entidad.setUrlFotoPerfil(dto.urlFotoPerfil());
        entidad.setBiografia(dto.biografia());
        return entidad;
    }

    public ArrendadorRespuestaDto toRespuestaDto(Arrendador entidad) {
        return new ArrendadorRespuestaDto(
            entidad.getId(),
            entidad.getCuentaUsuario().getId(),
            null, 
            entidad.getNumeroDocumento(),
            entidad.getNombres(),
            entidad.getApellidos(),
            entidad.getUrlFotoPerfil(),
            entidad.getBiografia(),
            entidad.getCreadoEn(),
            entidad.getActualizadoEn()
        );
    }

    public ArrendadorResumenDto toResumenDto(Arrendador entidad) {
        return new ArrendadorResumenDto(
            entidad.getId(),
            entidad.getNombres(),
            entidad.getApellidos(),
            entidad.getUrlFotoPerfil(),
            entidad.getBiografia()
        );
    }
}