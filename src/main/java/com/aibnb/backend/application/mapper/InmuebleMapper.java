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

                CatalogoDto tipoInmuebleDto = new CatalogoDto(
                                inmueble.getTipoInmueble().getId(),
                                inmueble.getTipoInmueble().getCodigo(),
                                inmueble.getTipoInmueble().getNombre());

                MunicipioDto municipioDto = new MunicipioDto(
                                inmueble.getMunicipio().getId(),
                                inmueble.getMunicipio().getCodigoDane(),
                                inmueble.getMunicipio().getNombre(),
                                new DepartamentoDto(
                                                inmueble.getMunicipio().getDepartamento().getId(),
                                                inmueble.getMunicipio().getDepartamento().getCodigoDane(),
                                                inmueble.getMunicipio().getDepartamento().getNombre()));

                List<CatalogoDto> comodidadesDto = inmueble.getComodidades() != null
                                ? inmueble.getComodidades().stream()
                                                .map(ic -> new CatalogoDto(
                                                                ic.getComodidad().getId(),
                                                                ic.getComodidad().getCodigo(),
                                                                ic.getComodidad().getNombre()))
                                                .collect(Collectors.toList())
                                : new ArrayList<>();

                List<ImagenInmuebleRespuestaDto> imagenesDto = inmueble.getImagenes() != null
                                ? inmueble.getImagenes().stream()
                                                .map(this::toImagenDto)
                                                .collect(Collectors.toList())
                                : new ArrayList<>();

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
                                inmueble.getActualizadoEn());
        }

        public ImagenInmuebleRespuestaDto toImagenDto(ImagenInmueble imagen) {
                return new ImagenInmuebleRespuestaDto(
                                imagen.getId(),
                                imagen.getUrl(),
                                imagen.getPosicion(),
                                imagen.isEsPortada());
        }
}