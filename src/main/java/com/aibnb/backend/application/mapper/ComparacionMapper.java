
package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ComparacionMapper {

    public InmuebleComparacionDto toDto(Publicacion publicacion) {
        var inmueble = publicacion.getInmueble();
        var municipio = inmueble.getMunicipio();
        var departamento = municipio.getDepartamento();

        String portada = inmueble.getImagenes().stream()
                .filter(ImagenInmueble::isEsPortada)
                .map(ImagenInmueble::getUrl)
                .findFirst()
                .orElseGet(() -> inmueble.getImagenes().stream()
                        .findFirst()
                        .map(ImagenInmueble::getUrl)
                        .orElse(null));

        List<String> comodidades = inmueble.getComodidades().stream()
                .map(InmuebleComodidad::getComodidad)
                .map(c -> c.getNombre())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        BigDecimal precioPorM2 = null;

        if (inmueble.getAreaM2() != null
                && inmueble.getAreaM2().compareTo(BigDecimal.ZERO) > 0) {
            precioPorM2 = publicacion.getPrecioPorNoche()
                    .divide(inmueble.getAreaM2(), 2, RoundingMode.HALF_UP);
        }

        return new InmuebleComparacionDto(
                publicacion.getId(),
                publicacion.getTitulo(),
                portada,
                inmueble.getTipoInmueble().getNombre(),
                municipio.getNombre(),
                departamento.getNombre(),
                inmueble.getDireccion(),
                inmueble.getLatitud(),
                inmueble.getLongitud(),
                publicacion.getPrecioPorNoche(),
                publicacion.getMoneda(),
                inmueble.getAreaM2(),
                precioPorM2,
                inmueble.getHabitaciones(),
                inmueble.getCamas(),
                inmueble.getBanos(),
                inmueble.getMaxHuespedes(),
                comodidades
        );
    }
}
