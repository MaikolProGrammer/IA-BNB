package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.publicacion.PublicacionFiltroDto;
import com.aibnb.backend.application.dto.recomendacion.DetalleCriterioDto;
import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import com.aibnb.backend.application.dto.recomendacion.RecomendacionDto;
import com.aibnb.backend.application.dto.recomendacion.ResultadoRecomendacionDto;
import com.aibnb.backend.application.mapper.PublicacionMapper;
import com.aibnb.backend.application.matching.CriterioCoincidencia;
import com.aibnb.backend.application.service.RecomendacionService;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionSpecifications;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecomendacionServiceImpl implements RecomendacionService {

    private static final int LIMITE_MAXIMO = 50;
    /** Puntaje mínimo (0-100) para considerar que un inmueble cumple las preferencias. */
    static final int UMBRAL_COINCIDENCIA = 70;
    private static final int MAX_CERCANAS = 3;
    private static final PublicacionFiltroDto SIN_FILTRO =
            new PublicacionFiltroDto(null, null, null, null, null, null, null, null, null, null, null, null);

    private final PublicacionRepository publicacionRepository;
    private final PublicacionMapper publicacionMapper;
    private final List<CriterioCoincidencia> criterios;

    public RecomendacionServiceImpl(PublicacionRepository publicacionRepository,
                                    PublicacionMapper publicacionMapper,
                                    List<CriterioCoincidencia> criterios) {
        this.publicacionRepository = publicacionRepository;
        this.publicacionMapper = publicacionMapper;
        this.criterios = criterios;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecomendacionDto> recomendar(PreferenciasDto preferencias, int limite) {
        if (preferencias == null || preferencias.estaVacia()) {
            throw new IllegalArgumentException("Indica al menos una preferencia para calcular la coincidencia.");
        }
        int tope = Math.max(1, Math.min(limite, LIMITE_MAXIMO));

        return publicacionRepository.findAll(PublicacionSpecifications.conFiltro(SIN_FILTRO)).stream()
                .map(publicacion -> puntuar(publicacion, preferencias))
                .sorted(Comparator.comparingInt(Puntuada::puntaje).reversed()
                        .thenComparing(Puntuada::publicadaEn,
                                Comparator.nullsLast(Comparator.<java.time.Instant>reverseOrder())))
                .limit(tope)
                .map(p -> new RecomendacionDto(
                        publicacionMapper.toResumenDto(p.publicacion()), p.puntaje(), p.desglose()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoRecomendacionDto buscarCoincidencias(PreferenciasDto preferencias, int limite) {
        int tope = Math.max(1, Math.min(limite, LIMITE_MAXIMO));
        List<RecomendacionDto> ranking = recomendar(preferencias, LIMITE_MAXIMO);

        List<RecomendacionDto> coinciden = ranking.stream()
                .filter(r -> r.puntaje() >= UMBRAL_COINCIDENCIA)
                .limit(tope)
                .toList();
        if (!coinciden.isEmpty()) {
            return new ResultadoRecomendacionDto(coinciden, true, UMBRAL_COINCIDENCIA, null);
        }
        if (ranking.isEmpty()) {
            return new ResultadoRecomendacionDto(List.of(), false, UMBRAL_COINCIDENCIA,
                    "Todavía no hay inmuebles publicados.");
        }
        return new ResultadoRecomendacionDto(
                ranking.stream().limit(Math.min(tope, MAX_CERCANAS)).toList(),
                false,
                UMBRAL_COINCIDENCIA,
                "No hay suficientes inmuebles que cumplan tus criterios. Amplía o modifica tu búsqueda; "
                        + "estas son las opciones más cercanas.");
    }

    private Puntuada puntuar(Publicacion publicacion, PreferenciasDto preferencias) {
        double suma = 0;
        double pesos = 0;
        List<DetalleCriterioDto> desglose = new ArrayList<>();
        for (CriterioCoincidencia criterio : criterios) {
            Optional<Double> cumplimiento = criterio.evaluar(publicacion, preferencias);
            if (cumplimiento.isPresent()) {
                suma += criterio.peso() * cumplimiento.get();
                pesos += criterio.peso();
                desglose.add(new DetalleCriterioDto(criterio.nombre(), porcentaje(cumplimiento.get())));
            }
        }
        int puntaje = pesos == 0 ? 0 : porcentaje(suma / pesos);
        return new Puntuada(publicacion, puntaje, desglose);
    }

    private static int porcentaje(double fraccion) {
        return (int) Math.round(Math.max(0.0, Math.min(1.0, fraccion)) * 100);
    }

    private record Puntuada(Publicacion publicacion, int puntaje, List<DetalleCriterioDto> desglose) {
        java.time.Instant publicadaEn() {
            return publicacion.getPublicadaEn();
        }
    }
}
