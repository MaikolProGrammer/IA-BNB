package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.DepartamentoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import com.aibnb.backend.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

@Component
public class CatalogoMapper {

    public DepartamentoDto aDepartamentoDto(Departamento entidad) {
        if (entidad == null) {
            return null;
        }
        return new DepartamentoDto(
                entidad.getId(),
                entidad.getCodigoDane(),
                entidad.getNombre()
        );
    }

    public MunicipioDto aMunicipioDto(Municipio entidad) {
        if (entidad == null) {
            return null;
        }
        return new MunicipioDto(
                entidad.getId(),
                entidad.getCodigoDane(),
                entidad.getNombre(),
                aDepartamentoDto(entidad.getDepartamento())
        );
    }

    public CatalogoDto aCatalogoDto(TipoInmueble entidad) {
        if (entidad == null) {
            return null;
        }
        return new CatalogoDto(
                entidad.getId(),
                entidad.getCodigo(),
                entidad.getNombre()
        );
    }

    public CatalogoDto aCatalogoDto(Comodidad entidad) {
        if (entidad == null) {
            return null;
        }
        return new CatalogoDto(
                entidad.getId(),
                entidad.getCodigo(),
                entidad.getNombre()
        );
    }

    public CatalogoDto aCatalogoDto(TipoContacto entidad) {
        if (entidad == null) {
            return null;
        }
        return new CatalogoDto(
                entidad.getId(),
                entidad.getCodigo(),
                entidad.getNombre()
        );
    }

    public CatalogoDto aCatalogoDto(TipoDocumento entidad) {
        if (entidad == null) {
            return null;
        }
        return new CatalogoDto(
                entidad.getId(),
                entidad.getCodigo(),
                entidad.getNombre()
        );
    }
}