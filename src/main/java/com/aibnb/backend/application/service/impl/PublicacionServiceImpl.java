package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.publicacion.*;
import com.aibnb.backend.application.mapper.PublicacionMapper;
import com.aibnb.backend.application.service.PublicacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublicacionServiceImpl implements PublicacionService {

    private final PublicacionRepository publicacionRepository;
    private final InmuebleRepository inmuebleRepository;
    private final PublicacionMapper publicacionMapper;

    public PublicacionServiceImpl(PublicacionRepository publicacionRepository,
            InmuebleRepository inmuebleRepository,
            PublicacionMapper publicacionMapper) {
        this.publicacionRepository = publicacionRepository;
        this.inmuebleRepository = inmuebleRepository;
        this.publicacionMapper = publicacionMapper;
    }

    @Override
    @Transactional
    public PublicacionRespuestaDto crear(Long cuentaUsuarioId, PublicacionCrearDto dto) {
    
        Inmueble inmueble = inmuebleRepository.findById(dto.inmuebleId())
                .orElseThrow(() -> new RuntimeException("Inmueble no encontrado"));

        if (!inmueble.getArrendador().getId().equals(cuentaUsuarioId) || inmueble.getEliminadoEn() != null) {
            throw new RuntimeException("Inmueble no encontrado o no autorizado");
        }

        boolean yaTienePublicacion = publicacionRepository.findAll().stream()
                .anyMatch(p -> p.getInmueble().getId().equals(inmueble.getId()) && p.getEliminadoEn() == null);

        if (yaTienePublicacion) {
            throw new RuntimeException("Este inmueble ya tiene una publicación asociada.");
        }

        Publicacion publicacion = publicacionMapper.toEntidad(dto);
        publicacion.setInmueble(inmueble);
        publicacion.setEstado(EstadoPublicacion.BORRADOR);

        Publicacion guardada = publicacionRepository.save(publicacion);
        return publicacionMapper.toRespuestaDto(guardada);
    }

    @Override
    @Transactional
    public PublicacionRespuestaDto actualizar(Long cuentaUsuarioId, Long publicacionId, PublicacionActualizarDto dto) {
        Publicacion publicacion = obtenerPublicacionValidada(cuentaUsuarioId, publicacionId);

        // Uso de EstadoPublicacion.PUBLICADA según el nuevo Enum
        if (dto.estado() == EstadoPublicacion.PUBLICADA && publicacion.getEstado() != EstadoPublicacion.PUBLICADA) {
            if (publicacion.getPublicadaEn() == null) {
                publicacion.setPublicadaEn(Instant.now());
            }
        }

        publicacionMapper.actualizarEntidad(publicacion, dto);
        Publicacion actualizada = publicacionRepository.save(publicacion);

        return publicacionMapper.toRespuestaDto(actualizada);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicacionRespuestaDto obtenerPorIdYArrendador(Long cuentaUsuarioId, Long publicacionId) {
        Publicacion publicacion = obtenerPublicacionValidada(cuentaUsuarioId, publicacionId);
        return publicacionMapper.toRespuestaDto(publicacion);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublicacionRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable) {
        // Filtramos en memoria
        List<PublicacionRespuestaDto> lista = publicacionRepository.findAll().stream()
                .filter(p -> p.getInmueble().getArrendador().getId().equals(cuentaUsuarioId))
                .filter(p -> p.getEliminadoEn() == null)
                .map(publicacionMapper::toRespuestaDto)
                .collect(Collectors.toList());

        return paginarListaEnMemoria(lista, pageable);
    }

    @Override
    @Transactional
    public void eliminar(Long cuentaUsuarioId, Long publicacionId) {
        Publicacion publicacion = obtenerPublicacionValidada(cuentaUsuarioId, publicacionId);

        publicacion.setEliminadoEn(Instant.now());
        publicacion.setEstado(EstadoPublicacion.ELIMINADO);
        publicacionRepository.save(publicacion);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublicacionResumenDto> buscar(PublicacionFiltroDto filtro, Pageable pageable) {
        // Filtrado por precio en memoria simulando consulta dinámica
        List<PublicacionResumenDto> listaFiltrada = publicacionRepository.findAll().stream()
                .filter(p -> p.getEliminadoEn() == null)
                .filter(p -> p.getEstado() == EstadoPublicacion.PUBLICADA) // Solo las publicadas
                .filter(p -> filtro == null || filtro.precioMin() == null
                        || p.getPrecioPorNoche().compareTo(filtro.precioMin()) >= 0)
                .filter(p -> filtro == null || filtro.precioMax() == null
                        || p.getPrecioPorNoche().compareTo(filtro.precioMax()) <= 0)
                .map(publicacionMapper::toResumenDto)
                .collect(Collectors.toList());

        return paginarListaEnMemoria(listaFiltrada, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicacionDetalleDto obtenerDetallePublico(Long publicacionId) {
        Publicacion publicacion = publicacionRepository.findById(publicacionId)
                .orElseThrow(() -> new RuntimeException("Publicación no encontrada"));

        if (publicacion.getEliminadoEn() != null || publicacion.getEstado() != EstadoPublicacion.PUBLICADA) {
            throw new RuntimeException("La publicación no está disponible");
        }

        return publicacionMapper.toDetalleDto(publicacion);
    }

    // =================================================================================
    // Métodos Auxiliares
    // =================================================================================

    private Publicacion obtenerPublicacionValidada(Long cuentaUsuarioId, Long publicacionId) {
        Publicacion publicacion = publicacionRepository.findById(publicacionId)
                .orElseThrow(() -> new RuntimeException("Publicación no encontrada"));

        // Validar en código que pertenezca al usuario y no esté eliminada
        if (!publicacion.getInmueble().getArrendador().getId().equals(cuentaUsuarioId)
                || publicacion.getEliminadoEn() != null) {
            throw new RuntimeException("Publicación no encontrada o no autorizada");
        }
        return publicacion;
    }

    private <T> Page<T> paginarListaEnMemoria(List<T> lista, Pageable pageable) {
        int inicio = (int) pageable.getOffset();
        int fin = Math.min((inicio + pageable.getPageSize()), lista.size());
        List<T> subLista = (inicio <= fin) ? lista.subList(inicio, fin) : List.of();
        return new PageImpl<>(subLista, pageable, lista.size());
    }
}