package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.DepartamentoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleRespuestaDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class InmuebleMapper {

    public InmuebleRespuestaDto toRespuestaDto(Inmueble inmueble) {
        // 1. Mapear TipoInmueble agregando el getCodigo()
        CatalogoDto tipoInmuebleDto = new CatalogoDto(
                inmueble.getTipoInmueble().getId(),
                inmueble.getTipoInmueble().getCodigo(),
                inmueble.getTipoInmueble().getNombre()
        );

        // 2. Mapear Municipio y su Departamento (agregando getCodigo al departamento)
        MunicipioDto municipioDto = new MunicipioDto(
                inmueble.getMunicipio().getId(),
                inmueble.getMunicipio().getCodigoDane(), // <-- 1. Faltaba el codigoDane del municipio
                inmueble.getMunicipio().getNombre(),
                new DepartamentoDto(                     // <-- 2. Debe ser DepartamentoDto, no CatalogoDto
                        inmueble.getMunicipio().getDepartamento().getId(),
                        inmueble.getMunicipio().getDepartamento().getCodigoDane(), // (O getCodigo(), según tu entidad)
                        inmueble.getMunicipio().getDepartamento().getNombre()
                )
        );

        // 3. Mapear Comodidades agregando el getCodigo()
        List<CatalogoDto> comodidadesDto = inmueble.getComodidades() != null
                ? inmueble.getComodidades().stream()
                .map(ic -> new CatalogoDto(
                        ic.getComodidad().getId(), 
                        ic.getComodidad().getCodigo(), 
                        ic.getComodidad().getNombre()
                ))
                .collect(Collectors.toList())
                : new ArrayList<>();

        // 4. Mapear Imágenes (esto se mantiene igual)
        List<ImagenInmuebleRespuestaDto> imagenesDto = inmueble.getImagenes() != null
                ? inmueble.getImagenes().stream()
                .map(this::toImagenDto)
                .collect(Collectors.toList())
                : new ArrayList<>();

        // 5. Retornar el DTO principal
        return new InmuebleRespuestaDto(
                inmueble.getId(),
                inmueble.getArrendador().getId(),
                tipoInmuebleDto,
                municipioDto,
                inmueble.getDireccion(),
                inmueble.getLatitud(),
                inmueble.getLongitud(),
                inmueble.getMaxHuespedes(),
                inmueble.getHabitaciones(),
                inmueble.getCamas(),
                inmueble.getBanos(),
                inmueble.getAreaM2(),
                comodidadesDto,
                imagenesDto,
                inmueble.getCreadoEn(),
                inmueble.getActualizadoEn()
        );
    }

    public ImagenInmuebleRespuestaDto toImagenDto(ImagenInmueble imagen) {
        return new ImagenInmuebleRespuestaDto(
                imagen.getId(),
                imagen.getUrl(),
                imagen.getPosicion(),
                imagen.isEsPortada()
        );
    }
}