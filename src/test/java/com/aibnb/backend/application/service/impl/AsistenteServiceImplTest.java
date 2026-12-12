package com.aibnb.backend.application.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.aibnb.backend.application.ai.ProveedorIa;
import com.aibnb.backend.application.ai.ProveedorIaNoConfiguradoException;
import com.aibnb.backend.application.ai.RespuestaIa;
import com.aibnb.backend.application.ai.RolMensaje;
import com.aibnb.backend.application.ai.SolicitudIa;
import com.aibnb.backend.application.dto.asistente.ConsultaAsistenteDto;
import com.aibnb.backend.application.dto.asistente.ContextoCatalogoDto;
import com.aibnb.backend.application.dto.asistente.MensajeAsistenteDto;
import com.aibnb.backend.application.dto.recomendacion.PreferenciasDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AsistenteServiceImplTest {

    private final ProveedorIa proveedor = mock(ProveedorIa.class);
    private final ContextoCatalogoBuilder contexto = mock(ContextoCatalogoBuilder.class);
    private final AsistenteServiceImpl service = new AsistenteServiceImpl(proveedor, contexto);

    private static ContextoCatalogoDto catalogo(String texto) {
        return new ContextoCatalogoDto(texto, Set.of());
    }

    private static ConsultaAsistenteDto consulta(String mensaje) {
        return new ConsultaAsistenteDto(mensaje, List.of(), null, null);
    }

    private SolicitudIa solicitudEnviada() {
        ArgumentCaptor<SolicitudIa> captor = ArgumentCaptor.forClass(SolicitudIa.class);
        verify(proveedor).completar(captor.capture());
        return captor.getValue();
    }

    @Test
    void enviaCatalogoEnLaInstruccionYElMensajeAlFinal() {
        when(contexto.construir(null, null)).thenReturn(catalogo("[ID 1] Cabaña"));
        when(proveedor.completar(any())).thenReturn(new RespuestaIa("Hola"));

        var respuesta = service.responder(new ConsultaAsistenteDto("  ¿Hay cabañas? ",
                List.of(new MensajeAsistenteDto(RolMensaje.USUARIO, "hola"),
                        new MensajeAsistenteDto(RolMensaje.ASISTENTE, "buenas")), null, null));

        assertEquals("Hola", respuesta.respuesta());
        SolicitudIa enviada = solicitudEnviada();
        assertTrue(enviada.instruccionSistema().contains("<catalogo>\n[ID 1] Cabaña\n</catalogo>"));
        assertEquals(3, enviada.mensajes().size());
        assertEquals(RolMensaje.USUARIO, enviada.mensajes().get(2).rol());
        assertEquals("¿Hay cabañas?", enviada.mensajes().get(2).contenido());
    }

    @Test
    void indicaCuandoNoHayInmueblesPublicados() {
        when(contexto.construir(any(), any())).thenReturn(catalogo(""));
        when(proveedor.completar(any())).thenReturn(new RespuestaIa("ok"));

        service.responder(consulta("hola"));

        assertTrue(solicitudEnviada().instruccionSistema().contains("(no hay inmuebles publicados)"));
    }

    @Test
    void entregaAlContextoLaPublicacionYLasPreferencias() {
        var prefs = new PreferenciasDto(null, 4, null, null, null, null, null);
        when(contexto.construir(7L, prefs)).thenReturn(catalogo("x"));
        when(proveedor.completar(any())).thenReturn(new RespuestaIa("ok"));

        service.responder(new ConsultaAsistenteDto("hola", List.of(), prefs, 7L));

        verify(contexto).construir(eq(7L), eq(prefs));
    }

    @Test
    void conservaSoloLosUltimosDiezMensajesDelHistorial() {
        when(contexto.construir(any(), any())).thenReturn(catalogo("x"));
        when(proveedor.completar(any())).thenReturn(new RespuestaIa("ok"));
        List<MensajeAsistenteDto> historial = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            historial.add(new MensajeAsistenteDto(RolMensaje.USUARIO, "m" + i));
        }

        service.responder(new ConsultaAsistenteDto("nuevo", historial, null, null));

        SolicitudIa enviada = solicitudEnviada();
        assertEquals(11, enviada.mensajes().size());
        assertEquals("m4", enviada.mensajes().get(0).contenido());
    }

    @Test
    void recortaLasRespuestasLargasDelHistorialEnVezDeRechazarlas() {
        when(contexto.construir(any(), any())).thenReturn(catalogo("x"));
        when(proveedor.completar(any())).thenReturn(new RespuestaIa("ok"));
        String respuestaLarga = "a".repeat(AsistenteServiceImpl.MAX_CARACTERES_HISTORIAL + 500);

        service.responder(new ConsultaAsistenteDto("compara esas dos",
                List.of(new MensajeAsistenteDto(RolMensaje.ASISTENTE, respuestaLarga)), null, null));

        SolicitudIa enviada = solicitudEnviada();
        assertEquals(AsistenteServiceImpl.MAX_CARACTERES_HISTORIAL + 1, enviada.mensajes().get(0).contenido().length());
        assertEquals("compara esas dos", enviada.mensajes().get(1).contenido());
    }

    @Test
    void rechazaConsultasInvalidasSinLlamarAlProveedor() {
        assertThrows(IllegalArgumentException.class, () -> service.responder(null));
        assertThrows(IllegalArgumentException.class, () -> service.responder(consulta(null)));
        assertThrows(IllegalArgumentException.class, () -> service.responder(consulta("   ")));
        assertThrows(IllegalArgumentException.class, () -> service.responder(consulta("a".repeat(1001))));
        assertThrows(IllegalArgumentException.class, () -> service.responder(new ConsultaAsistenteDto(
                "hola", List.of(new MensajeAsistenteDto(null, "x")), null, null)));
        assertThrows(IllegalArgumentException.class, () -> service.responder(new ConsultaAsistenteDto(
                "hola", List.of(new MensajeAsistenteDto(RolMensaje.USUARIO, " ")), null, null)));
        verifyNoInteractions(proveedor);
    }

    @Test
    void propagaLaFaltaDeApiKey() {
        when(contexto.construir(any(), any())).thenReturn(catalogo("x"));
        when(proveedor.completar(any())).thenThrow(new ProveedorIaNoConfiguradoException("sin key"));

        assertThrows(ProveedorIaNoConfiguradoException.class, () -> service.responder(consulta("hola")));
    }

    @Test
    void soloDejaMostrarImagenesDelCatalogoYEnlacesInternos() {
        when(contexto.construir(any(), any())).thenReturn(
                new ContextoCatalogoDto("x", Set.of("https://img.test/cabana.jpg")));
        when(proveedor.completar(any())).thenReturn(new RespuestaIa(
                "**Cabaña** ![foto](https://img.test/cabana.jpg) ![espía](https://evil.test/p.png?q=secreto) "
                        + "[ver](/publicaciones/5) [malo](https://evil.test)"));

        String respuesta = service.responder(consulta("hola")).respuesta();

        assertEquals("**Cabaña** ![foto](https://img.test/cabana.jpg)  [ver](/publicaciones/5) malo", respuesta);
    }
}
