package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.publicacion.*;
import com.aibnb.backend.application.geo.DistanciaGeografica;
import com.aibnb.backend.application.mapper.PublicacionMapper;
import com.aibnb.backend.application.service.PublicacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublicacionServiceImpl implements PublicacionService {

    private final PublicacionRepository publicacionRepository;
    private final InmuebleRepository inmuebleRepository;
    private final PublicacionMapper publicacionMapper;
    private final ArrendadorRepository arrendadorRepository;

    public PublicacionServiceImpl(PublicacionRepository publicacionRepository,
            InmuebleRepository inmuebleRepository,
            PublicacionMapper publicacionMapper,
            ArrendadorRepository arrendadorRepository) {
        this.publicacionRepository = publicacionRepository;
        this.inmuebleRepository = inmuebleRepository;
        this.publicacionMapper = publicacionMapper;
        this.arrendadorRepository = arrendadorRepository;
    }

    @Override
    @Transactional
    public PublicacionRespuestaDto crear(Long cuentaUsuarioId, PublicacionCrearDto dto) {

        Inmueble inmueble = inmuebleRepository.findById(dto.inmuebleId())
                .orElseThrow(() -> new RuntimeException("Inmueble no encontrado"));

        if (!inmueble.getArrendador().getId().equals(arrendadorIdDe(cuentaUsuarioId)) || inmueble.getEliminadoEn() != null) {
            throw new RuntimeException("Inmueble no encontrado o no autorizado");
        }

        boolean yaTienePublicacion = publicacionRepository.findByInmuebleId(inmueble.getId()).stream()
                .anyMatch(p -> p.getEliminadoEn() == null);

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
    public Optional<PublicacionRespuestaDto> obtenerPorInmueble(Long cuentaUsuarioId, Long inmuebleId) {
        Long arrendadorId = arrendadorIdDe(cuentaUsuarioId);
        return publicacionRepository.findByInmuebleId(inmuebleId).stream()
                .filter(p -> p.getEliminadoEn() == null)
                .filter(p -> p.getInmueble().getArrendador().getId().equals(arrendadorId))
                .findFirst()
                .map(publicacionMapper::toRespuestaDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublicacionRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable) {

        Long arrendadorId = arrendadorIdDe(cuentaUsuarioId);
        List<PublicacionRespuestaDto> lista = publicacionRepository.findAll().stream()
                .filter(p -> p.getInmueble().getArrendador().getId().equals(arrendadorId))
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
        PublicacionFiltroDto criterios = filtro != null ? filtro
                : new PublicacionFiltroDto(null, null, null, null, null, null, null, null, null, null, null, null);
        var spec = PublicacionSpecifications.conFiltro(criterios);

        // Sin ubicación del usuario: todos los filtros y la paginación se resuelven en la base de datos.
        if (!criterios.tieneUbicacion()) {
            return publicacionRepository.findAll(spec, pageable).map(publicacionMapper::toResumenDto);
        }

        // Con ubicación (NR-04): se calcula la distancia en km a cada inmueble con Haversine.
        // Si además hay radio, la bounding box de la spec ya trajo pocos candidatos y aquí se descartan
        // los que quedan fuera del radio. Se ordena por cercanía; los inmuebles sin coordenadas
        // (solo posible sin radio) van al final, sin distancia.
        List<PublicacionResumenDto> resultados = new ArrayList<>();
        for (Publicacion p : publicacionRepository.findAll(spec)) {
            Inmueble i = p.getInmueble();
            Double km = DistanciaGeografica.kilometros(
                    BigDecimal.valueOf(criterios.lat()), BigDecimal.valueOf(criterios.lng()),
                    i.getLatitud(), i.getLongitud());
            if (criterios.tieneRadio() && (km == null || km > criterios.radioKm())) {
                continue;
            }
            PublicacionResumenDto resumen = publicacionMapper.toResumenDto(p);
            resultados.add(km == null ? resumen : resumen.conDistancia(Math.round(km * 10) / 10.0));
        }
        resultados.sort(Comparator.comparing(PublicacionResumenDto::distanciaKm,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return paginarListaEnMemoria(resultados, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicacionMapaDto> buscarParaMapa(PublicacionFiltroDto filtro) {
        PublicacionFiltroDto criterios = filtro != null ? filtro
                : new PublicacionFiltroDto(null, null, null, null, null, null, null, null, null, null, null, null);

        return publicacionRepository
                .findAll(PublicacionSpecifications.conFiltro(criterios))
                .stream()
                .filter(publicacion -> {
                    Inmueble inmueble = publicacion.getInmueble();
                    return inmueble.getLatitud() != null && inmueble.getLongitud() != null;
                })
                .map(publicacionMapper::toMapaDto)
                .toList();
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

    /**
     * Los métodos públicos reciben el id de la CUENTA autenticada; la propiedad se valida contra el
     * arrendador de esa cuenta. (Antes se comparaba el id de cuenta con el id de arrendador, que solo
     * coinciden por casualidad.)
     */
    private Long arrendadorIdDe(Long cuentaUsuarioId) {
        return arrendadorRepository.findByCuentaUsuarioId(cuentaUsuarioId)
                .orElseThrow(() -> new RuntimeException("Perfil de arrendador no encontrado"))
                .getId();
    }

    private Publicacion obtenerPublicacionValidada(Long cuentaUsuarioId, Long publicacionId) {
        Publicacion publicacion = publicacionRepository.findById(publicacionId)
                .orElseThrow(() -> new RuntimeException("Publicación no encontrada"));

        if (!publicacion.getInmueble().getArrendador().getId().equals(arrendadorIdDe(cuentaUsuarioId))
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