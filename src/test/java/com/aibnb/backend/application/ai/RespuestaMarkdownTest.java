package com.aibnb.backend.application.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import org.junit.jupiter.api.Test;

class RespuestaMarkdownTest {

    private static final Set<String> IMAGENES = Set.of("https://img.test/a.jpg");

    private static String restringir(String texto) {
        return RespuestaMarkdown.restringir(texto, IMAGENES);
    }

    @Test
    void conservaFormatoDeTextoListasYTablas() {
        String md = "## Opciones\n\n- **Cabaña** `120000`\n- _Apto_\n\n| a | b |\n|---|---|\n| 1 | 2 |";
        assertEquals(md, restringir(md));
    }

    @Test
    void conservaImagenesDelCatalogoYQuitaLasDemas() {
        assertEquals("![Cabaña](https://img.test/a.jpg)", restringir("![Cabaña](https://img.test/a.jpg)"));
        assertEquals("", restringir("![x](https://evil.test/p.png?q=datos)"));
        assertEquals("", restringir("![x](https://img.test/a.jpg.evil.png)"));
        assertEquals("", restringir("![x](https://evil.test/p.png \"titulo\")"));
    }

    @Test
    void quitaImagenesPorReferenciaYSusDefiniciones() {
        assertEquals("hola", restringir("hola\n![x][r]\n[r]: https://evil.test/p.png"));
    }

    @Test
    void soloDejaEnlacesInternosAPublicaciones() {
        assertEquals("[ver](/publicaciones/12)", restringir("[ver](/publicaciones/12)"));
        assertEquals("ir", restringir("[ir](https://evil.test)"));
        assertEquals("ir", restringir("[ir](javascript:alert(1))".replace("alert(1)", "alert")));
        assertEquals("ir", restringir("[ir](/publicaciones/12/../../x)"));
    }

    @Test
    void eliminaHtmlCrudo() {
        assertEquals("hola", restringir("<img src=\"https://evil.test/x.png\">hola<script>"));
        assertEquals("precio < 100 y > 50", restringir("precio < 100 y > 50"));
    }

    @Test
    void textoNuloDaCadenaVacia() {
        assertEquals("", RespuestaMarkdown.restringir(null, IMAGENES));
    }
}
