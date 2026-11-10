package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import org.springframework.stereotype.Component;

@Component
public class ArrendadorMapper {

    public ArrendadorRespuestaDto toRespuestaDto(Arrendador entidad) {
        // Nota: Aquí tendrías que mapear también el CatalogoDto del Tipo de Documento
        return new ArrendadorRespuestaDto(
            entidad.getId(),
            entidad.getCuentaUsuario().getId(),
            null, // Aquí va el mapeo del tipoDocumento a CatalogoDto
            entidad.getNumeroDocumento(),
            entidad.getNombres(),
            entidad.getApellidos(),
            entidad.getUrlFotoPerfil(),
            entidad.getBiografia(),
            null, // Creado en (sacado de tu clase base EntidadAuditable si aplica)
            null  // Actualizado en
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