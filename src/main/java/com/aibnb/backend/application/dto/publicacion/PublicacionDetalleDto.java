package com.aibnb.backend.application.dto.publicacion;

import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Detalle público de una publicación con inmueble, arrendador y contactos. */
public record PublicacionDetalleDto(
        Long id,
        String titulo,
        String descripcion,
        BigDecimal precioPorNoche,
        String moneda,
        Instant publicadaEn,
        InmuebleRespuestaDto inmueble,
        ArrendadorResumenDto arrendador,
        List<ContactoArrendadorRespuestaDto> contactos) {
}
