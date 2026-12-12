package com.aibnb.backend.application.mapper;

import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Resume una publicación en una línea de texto compacta para dársela al modelo como contexto. */
@Component
public class AsistenteContextoMapper {

    private static final int MAX_DESCRIPCION = 300;

    public String toLinea(Publicacion publicacion) {
        Inmueble inmueble = publicacion.getInmueble();
        var municipio = inmueble.getMunicipio();

        String comodidades = inmueble.getComodidades().stream()
                .map(InmuebleComodidad::getComodidad)
                .map(c -> c.getNombre())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.joining(", "));

        StringBuilder linea = new StringBuilder()
                .append("[ID ").append(publicacion.getId()).append("] ")
                .append(limpiar(publicacion.getTitulo(), 200))
                .append(" | Tipo: ").append(limpiar(inmueble.getTipoInmueble().getNombre(), 100))
                .append(" | Ubicación: ").append(limpiar(municipio.getNombre(), 100))
                .append(", ").append(limpiar(municipio.getDepartamento().getNombre(), 100))
                .append(" | Precio: ").append(publicacion.getPrecioPorNoche().stripTrailingZeros().toPlainString())
                .append(' ').append(publicacion.getMoneda()).append(" por noche")
                .append(" | Capacidad: ").append(inmueble.getMaxHuespedes()).append(" huéspedes, ")
                .append(inmueble.getHabitaciones()).append(" habitaciones, ")
                .append(inmueble.getCamas()).append(" camas, ")
                .append(inmueble.getBanos()).append(" baños");
        if (inmueble.getAreaM2() != null) {
            linea.append(" | Área: ").append(inmueble.getAreaM2().stripTrailingZeros().toPlainString()).append(" m²");
        }
        linea.append(" | Comodidades: ").append(comodidades.isEmpty() ? "ninguna registrada" : limpiar(comodidades, 300))
                .append(" | Descripción: ").append(limpiar(publicacion.getDescripcion(), MAX_DESCRIPCION));
        return linea.toString();
    }

    /**
     * El texto lo escribe el arrendador, así que se trata como dato no confiable: una sola línea,
     * sin saltos ni caracteres {@code <>} con los que podría cerrar el bloque de catálogo.
     */
    private static String limpiar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        String plano = texto.replaceAll("[<>]", "").replaceAll("\\s+", " ").trim();
        return plano.length() <= maximo ? plano : plano.substring(0, maximo - 1) + "…";
    }
}
