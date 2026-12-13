package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.asistente.ContextoCatalogoDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionFiltroDto;
import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.RecomendacionDto;
import com.aibnb.backend.application.mapper.AsistenteContextoMapper;
import com.aibnb.backend.application.service.RecomendacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionSpecifications;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Arma el texto del catálogo que se le da al asistente. Va aparte de {@code AsistenteServiceImpl}
 * para que la transacción de lectura termine antes de la llamada HTTP al proveedor de IA.
 */
@Component
public class ContextoCatalogoBuilder {

    static final int MAX_PUBLICACIONES = 20;
    private static final PublicacionFiltroDto SIN_FILTRO =
            new PublicacionFiltroDto(null, null, null, null, null, null, null, null, null, null, null, null);

    private final PublicacionRepository publicacionRepository;
    private final RecomendacionService recomendacionService;
    private final AsistenteContextoMapper contextoMapper;

    public ContextoCatalogoBuilder(PublicacionRepository publicacionRepository,
                                   RecomendacionService recomendacionService,
                                   AsistenteContextoMapper contextoMapper) {
        this.publicacionRepository = publicacionRepository;
        this.recomendacionService = recomendacionService;
        this.contextoMapper = contextoMapper;
    }

    /**
     * @param publicacionId si se indica, el contexto es solo ese inmueble
     * @param preferencias  si no están vacías, el contexto va ordenado de mejor a peor coincidencia
     * @return una línea por publicación y las imágenes que el asistente puede mostrar
     */
    @Transactional(readOnly = true)
    public ContextoCatalogoDto construir(Long publicacionId, PreferenciasDto preferencias) {
        List<Publicacion> publicaciones = seleccionar(publicacionId, preferencias);
        String texto = publicaciones.stream()
                .map(contextoMapper::toLinea)
                .collect(Collectors.joining("\n"));
        Set<String> imagenes = publicaciones.stream()
                .map(contextoMapper::urlImagen)
                .flatMap(Optional::stream)
                .collect(Collectors.toUnmodifiableSet());
        return new ContextoCatalogoDto(texto, imagenes);
    }

    private List<Publicacion> seleccionar(Long publicacionId, PreferenciasDto preferencias) {
        if (publicacionId != null) {
            return List.of(publicacionRepository.findByIdAndEstado(publicacionId, EstadoPublicacion.PUBLICADA)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "La publicación consultada no existe o ya no está disponible.")));
        }
        if (preferencias != null && !preferencias.estaVacia()) {
            List<Long> ids = recomendacionService.recomendar(preferencias, MAX_PUBLICACIONES).stream()
                    .map(RecomendacionDto::publicacion)
                    .map(p -> p.id())
                    .toList();
            Map<Long, Publicacion> porId = publicacionRepository.findAllById(ids).stream()
                    .collect(Collectors.toMap(Publicacion::getId, Function.identity()));
            return ids.stream().map(porId::get).toList();
        }
        return publicacionRepository.findAll(
                PublicacionSpecifications.conFiltro(SIN_FILTRO),
                PageRequest.of(0, MAX_PUBLICACIONES, Sort.by(Sort.Direction.DESC, "publicadaEn"))).getContent();
    }
}
