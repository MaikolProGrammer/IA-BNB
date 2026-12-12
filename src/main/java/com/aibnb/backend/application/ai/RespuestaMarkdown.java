package com.aibnb.backend.application.ai;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Restringe el Markdown que genera el modelo antes de entregarlo al cliente. El texto del catálogo
 * lo escriben terceros, así que podría inducir al modelo a incrustar imágenes o enlaces hacia
 * servidores ajenos (por ejemplo para filtrar la conversación en la URL). Solo se conservan las
 * imágenes del catálogo, los enlaces internos a {@code /publicaciones/{id}} y el formato de texto.
 */
public final class RespuestaMarkdown {

    private static final Pattern HTML = Pattern.compile("</?[A-Za-z!][^>]*>");
    private static final Pattern DEFINICION_REFERENCIA = Pattern.compile("(?m)^\\s{0,3}\\[[^\\]]+]:\\s*\\S.*$");
    private static final Pattern IMAGEN_REFERENCIA = Pattern.compile("!\\[[^\\]]*]\\[[^\\]]*]");
    private static final Pattern ENLACE_O_IMAGEN =
            Pattern.compile("(!?)\\[([^\\]]*)]\\(\\s*<?([^)\\s>]*)>?(?:\\s+[^)]*)?\\)");
    private static final Pattern ENLACE_INTERNO = Pattern.compile("/publicaciones/\\d+");

    private RespuestaMarkdown() {
    }

    public static String restringir(String markdown, Set<String> imagenesPermitidas) {
        if (markdown == null) {
            return "";
        }
        String texto = HTML.matcher(markdown).replaceAll("");
        texto = DEFINICION_REFERENCIA.matcher(texto).replaceAll("");
        texto = IMAGEN_REFERENCIA.matcher(texto).replaceAll("");

        Matcher m = ENLACE_O_IMAGEN.matcher(texto);
        StringBuilder salida = new StringBuilder();
        while (m.find()) {
            boolean esImagen = !m.group(1).isEmpty();
            String descripcion = m.group(2);
            String url = m.group(3);
            String reemplazo;
            if (esImagen) {
                reemplazo = imagenesPermitidas.contains(url) ? "![" + descripcion + "](" + url + ")" : "";
            } else {
                reemplazo = ENLACE_INTERNO.matcher(url).matches() ? "[" + descripcion + "](" + url + ")" : descripcion;
            }
            m.appendReplacement(salida, Matcher.quoteReplacement(reemplazo));
        }
        m.appendTail(salida);
        return salida.toString().trim();
    }
}
