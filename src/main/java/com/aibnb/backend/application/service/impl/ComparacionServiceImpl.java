package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import com.aibnb.backend.application.mapper.ComparacionMapper;
import com.aibnb.backend.application.service.ComparacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComparacionServiceImpl implements ComparacionService {

    private static final int MIN_INMUEBLES = 2;
    private static final int MAX_INMUEBLES = 4;

    private final PublicacionRepository publicacionRepository;
    private final ComparacionMapper comparacionMapper;

    public ComparacionServiceImpl(
            PublicacionRepository publicacionRepository,
            ComparacionMapper comparacionMapper) {
        this.publicacionRepository = publicacionRepository;
        this.comparacionMapper = comparacionMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InmuebleComparacionDto> comparar(List<Long> publicacionIds) {

        if (publicacionIds == null
                || publicacionIds.size() < MIN_INMUEBLES
                || publicacionIds.size() > MAX_INMUEBLES) {
            throw new IllegalArgumentException(
                    "Selecciona entre 2 y 4 inmuebles para comparar.");
        }

        if (publicacionIds.stream().anyMatch(id -> id == null)
                || publicacionIds.stream().distinct().count() != publicacionIds.size()) {
            throw new IllegalArgumentException(
                    "La selección contiene identificadores inválidos o repetidos.");
        }

        Map<Long, Publicacion> publicaciones =
                publicacionRepository.findAllById(publicacionIds).stream()
                        .filter(p -> p.getEstado() == EstadoPublicacion.PUBLICADA
                                && p.getEliminadoEn() == null)
                        .collect(Collectors.toMap(
                                Publicacion::getId,
                                Function.identity()));

        if (publicaciones.size() != publicacionIds.size()) {
            throw new IllegalArgumentException(
                    "Una o más publicaciones no existen o ya no están disponibles.");
        }

        return publicacionIds.stream()
                .map(publicaciones::get)
                .map(comparacionMapper::toDto)
                .toList();
    }
}
