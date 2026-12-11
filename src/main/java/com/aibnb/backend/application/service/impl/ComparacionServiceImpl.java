package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import com.aibnb.backend.application.service.ComparacionService;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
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

    public ComparacionServiceImpl(PublicacionRepository publicacionRepository) {
        this.publicacionRepository = publicacionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InmuebleComparacionDto> comparar(List<Long> publicacionIds) {
        if (publicacionIds == null || publicacionIds.size() < MIN_INMUEBLES
                || publicacionIds.size() > MAX_INMUEBLES) {
            throw new IllegalArgumentException("Selecciona entre 2 y 4 inmuebles para comparar.");
        }
        if (publicacionIds.stream().anyMatch(id -> id == null)
                || publicacionIds.stream().distinct().count() != publicacionIds.size()) {
            throw new IllegalArgumentException("La selección contiene identificadores inválidos o repetidos.");
        }

        Map<Long, Publicacion> publicaciones = publicacionRepository.findAllById(publicacionIds).stream()
                .filter(p -> p.getEstado() == EstadoPublicacion.PUBLICADA && p.getEliminadoEn() == null)
                .collect(Collectors.toMap(Publicacion::getId, Function.identity()));

        if (publicaciones.size() != publicacionIds.size()) {
            throw new IllegalArgumentException("Una o más publicaciones no existen o ya no están disponibles.");
        }

        List<InmuebleComparacionDto> resultado = new ArrayList<>();
        for (Long id : publicacionIds) {
            resultado.add(mapear(publicaciones.get(id)));
        }
        return resultado;
    }

    private InmuebleComparacionDto mapear(Publicacion publicacion) {
        var inmueble = publicacion.getInmueble();
        var municipio = inmueble.getMunicipio();
        var departamento = municipio.getDepartamento();

        String portada = inmueble.getImagenes().stream()
                .filter(ImagenInmueble::isEsPortada)
                .map(ImagenInmueble::getUrl)
                .findFirst()
                .orElseGet(() -> inmueble.getImagenes().stream()
                        .findFirst().map(ImagenInmueble::getUrl).orElse(null));

        List<String> comodidades = inmueble.getComodidades().stream()
                .map(InmuebleComodidad::getComodidad)
                .map(c -> c.getNombre())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        BigDecimal precioPorM2 = null;
        if (inmueble.getAreaM2() != null && inmueble.getAreaM2().compareTo(BigDecimal.ZERO) > 0) {
            precioPorM2 = publicacion.getPrecioPorNoche()
                    .divide(inmueble.getAreaM2(), 2, RoundingMode.HALF_UP);
        }

        return new InmuebleComparacionDto(
                publicacion.getId(), publicacion.getTitulo(), portada,
                inmueble.getTipoInmueble().getNombre(), municipio.getNombre(), departamento.getNombre(),
                inmueble.getDireccion(), inmueble.getLatitud(), inmueble.getLongitud(),
                publicacion.getPrecioPorNoche(), publicacion.getMoneda(), inmueble.getAreaM2(), precioPorM2,
                inmueble.getHabitaciones(), inmueble.getCamas(), inmueble.getBanos(), inmueble.getMaxHuespedes(),
                comodidades);
    }
}
