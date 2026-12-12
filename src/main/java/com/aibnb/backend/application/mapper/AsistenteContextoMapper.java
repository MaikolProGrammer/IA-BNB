package com.aibnb.backend.application.mapper;

import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Resume una publicación en una línea de texto compacta para dársela al modelo como contexto. */
@Component
public class AsistenteContextoMapper {

    private static final int MAX_DESCRIPCION = 300;
    /** Solo HTTPS y sin caracteres que rompan la sintaxis Markdown ni permitan colar texto. */
    private static final Pattern URL_SEGURA = Pattern.compile("https://[^\\s()\\[\\]<>\"']+");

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
        urlImagen(publicacion).ifPresent(url -> linea.append(" | Imagen: ").append(url));
        linea.append(" | Comodidades: ").append(comodidades.isEmpty() ? "ninguna registrada" : limpiar(comodidades, 300))
                .append(" | Descripción: ").append(limpiar(publicacion.getDescripcion(), MAX_DESCRIPCION));
        return linea.toString();
    }

    /** URL de la imagen que el asistente puede mostrar de esta publicación (portada), si es utilizable. */
    public Optional<String> urlImagen(Publicacion publicacion) {
        var imagenes = publicacion.getInmueble().getImagenes();
        return imagenes.stream()
                .filter(ImagenInmueble::isEsPortada)
                .findFirst()
                .or(() -> imagenes.stream().findFirst())
                .map(ImagenInmueble::getUrl)
                .filter(url -> url != null && URL_SEGURA.matcher(url).matches());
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
