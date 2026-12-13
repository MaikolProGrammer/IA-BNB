package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.DepartamentoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import com.aibnb.backend.application.dto.publicacion.*;
import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PublicacionMapper {

        private final InmuebleMapper inmuebleMapper;

        public PublicacionMapper(InmuebleMapper inmuebleMapper) {
                this.inmuebleMapper = inmuebleMapper;
        }

        public PublicacionRespuestaDto toRespuestaDto(Publicacion publicacion) {
                return new PublicacionRespuestaDto(
                                publicacion.getId(),
                                publicacion.getInmueble().getId(),
                                publicacion.getTitulo(),
                                publicacion.getDescripcion(),
                                publicacion.getPrecioPorNoche(),
                                publicacion.getMoneda(),
                                publicacion.getEstado(),
                                publicacion.getPublicadaEn(),
                                publicacion.getCreadoEn(),
                                publicacion.getActualizadoEn());
        }

        public Publicacion toEntidad(PublicacionCrearDto dto) {
                Publicacion publicacion = new Publicacion();
                publicacion.setTitulo(dto.titulo());
                publicacion.setDescripcion(dto.descripcion());
                publicacion.setPrecioPorNoche(dto.precioPorNoche());
                publicacion.setMoneda(dto.moneda());
                // El inmueble se asigna en el servicio
                return publicacion;
        }

        public void actualizarEntidad(Publicacion publicacion, PublicacionActualizarDto dto) {
                if (dto.titulo() != null)
                        publicacion.setTitulo(dto.titulo());
                if (dto.descripcion() != null)
                        publicacion.setDescripcion(dto.descripcion());
                if (dto.precioPorNoche() != null)
                        publicacion.setPrecioPorNoche(dto.precioPorNoche());
                if (dto.moneda() != null)
                        publicacion.setMoneda(dto.moneda());
                if (dto.estado() != null)
                        publicacion.setEstado(dto.estado());
        }

        public PublicacionResumenDto toResumenDto(Publicacion publicacion) {
                CatalogoDto tipoInmuebleDto = new CatalogoDto(
                                publicacion.getInmueble().getTipoInmueble().getId(),
                                publicacion.getInmueble().getTipoInmueble().getCodigo(),
                                publicacion.getInmueble().getTipoInmueble().getNombre());

                MunicipioDto municipioDto = new MunicipioDto(
                                publicacion.getInmueble().getMunicipio().getId(),
                                publicacion.getInmueble().getMunicipio().getCodigoDane(),
                                publicacion.getInmueble().getMunicipio().getNombre(),
                                new DepartamentoDto(
                                                publicacion.getInmueble().getMunicipio().getDepartamento().getId(),
                                                publicacion.getInmueble().getMunicipio().getDepartamento()
                                                                .getCodigoDane(),
                                                publicacion.getInmueble().getMunicipio().getDepartamento()
                                                                .getNombre()));

                String urlPortada = obtenerUrlPortada(publicacion.getInmueble().getImagenes());

                return new PublicacionResumenDto(
                                publicacion.getId(),
                                publicacion.getTitulo(),
                                publicacion.getPrecioPorNoche(),
                                publicacion.getMoneda(),
                                tipoInmuebleDto,
                                municipioDto,
                                publicacion.getInmueble().getMaxHuespedes(),
                                urlPortada,
                                null);
        }

        public PublicacionMapaDto toMapaDto(Publicacion publicacion) {
                var inmueble = publicacion.getInmueble();

                        return new PublicacionMapaDto(
                                publicacion.getId(),
                                publicacion.getTitulo(),
                                publicacion.getPrecioPorNoche(),
                                publicacion.getMoneda(),
                                inmueble.getMunicipio().getNombre(),
                                inmueble.getLatitud(),
                                inmueble.getLongitud(),
                                obtenerUrlPortada(inmueble.getImagenes()));
        }

        public PublicacionDetalleDto toDetalleDto(Publicacion publicacion) {
                InmuebleRespuestaDto inmuebleDto = inmuebleMapper.toRespuestaDto(publicacion.getInmueble());

                ArrendadorResumenDto arrendadorDto = new ArrendadorResumenDto(
                                publicacion.getInmueble().getArrendador().getId(),
                                publicacion.getInmueble().getArrendador().getNombres(),
                                publicacion.getInmueble().getArrendador().getApellidos(),
                                publicacion.getInmueble().getArrendador().getUrlFotoPerfil(),
                                publicacion.getInmueble().getArrendador().getBiografia());

                List<ContactoArrendadorRespuestaDto> contactosDto = publicacion.getInmueble().getArrendador()
                                .getContactos() != null
                                                ? publicacion.getInmueble().getArrendador().getContactos().stream()
                                                                .map(c -> new ContactoArrendadorRespuestaDto(
                                                                                c.getId(),
                                                                                new CatalogoDto(c.getTipoContacto()
                                                                                                .getId(),
                                                                                                c.getTipoContacto()
                                                                                                                .getCodigo(),
                                                                                                c.getTipoContacto()
                                                                                                                .getNombre()),
                                                                                c.getValor(),
                                                                                c.isEsPrincipal()))
                                                                .collect(Collectors.toList())
                                                : new ArrayList<>();

                return new PublicacionDetalleDto(
                                publicacion.getId(),
                                publicacion.getTitulo(),
                                publicacion.getDescripcion(),
                                publicacion.getPrecioPorNoche(),
                                publicacion.getMoneda(),
                                publicacion.getPublicadaEn(),
                                inmuebleDto,
                                arrendadorDto,
                                contactosDto);
        }

        private String obtenerUrlPortada(List<ImagenInmueble> imagenes) {
                if (imagenes == null || imagenes.isEmpty()) {
                        return null;
                }
                return imagenes.stream()
                                .filter(ImagenInmueble::isEsPortada)
                                .findFirst()
                                .map(ImagenInmueble::getUrl)
                                .orElse(imagenes.get(0).getUrl());
        }
}