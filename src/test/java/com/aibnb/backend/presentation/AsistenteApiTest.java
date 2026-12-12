package com.aibnb.backend.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aibnb.backend.application.ai.ProveedorIa;
import com.aibnb.backend.application.ai.ProveedorIaException;
import com.aibnb.backend.application.ai.RespuestaIa;
import com.aibnb.backend.application.ai.SolicitudIa;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** API del asistente y de las recomendaciones contra la app real (H2 + seeders) con el proveedor de IA simulado. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AsistenteApiTest {

    @Autowired MockMvc mvc;
    @MockitoBean ProveedorIa proveedorIa;

    private org.springframework.test.web.servlet.ResultActions enviar(String url, String json, boolean conCsrf) throws Exception {
        var req = post(url).contentType(MediaType.APPLICATION_JSON).content(json);
        var resultado = mvc.perform(conCsrf ? req.with(csrf()) : req);
        if (!url.startsWith("/api/asistente") || !conCsrf) {
            return resultado;
        }
        // NFR-02: el asistente responde de forma asíncrona; se espera el despacho final de la respuesta
        var mvcResult = resultado.andReturn();
        if (!mvcResult.getRequest().isAsyncStarted()) {
            return resultado; // rechazada antes del controlador (por ejemplo, un cuerpo que no es JSON)
        }
        return mvc.perform(asyncDispatch(mvcResult));
    }

    @Test
    void visitanteConsultaAlAsistenteYRecibeLaRespuesta() throws Exception {
        AtomicReference<SolicitudIa> enviada = new AtomicReference<>();
        when(proveedorIa.completar(any())).thenAnswer(inv -> {
            enviada.set(inv.getArgument(0));
            return new RespuestaIa("Te recomiendo la cabaña.");
        });

        enviar("/api/asistente/mensajes", "{\"mensaje\":\"¿Qué cabañas hay?\",\"historial\":[]}", true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.respuesta").value("Te recomiendo la cabaña."));

        org.junit.jupiter.api.Assertions.assertTrue(
                enviada.get().instruccionSistema().contains("Cabaña Campestre en la Montaña"),
                "el catálogo sembrado debe ir en el contexto");
    }

    @Test
    void sinApiKeyResponde503ConElAvisoParaElChat() throws Exception {
        when(proveedorIa.completar(any())).thenThrow(new com.aibnb.backend.application.ai.ProveedorIaNoConfiguradoException(
                "El asistente no está disponible: no hay una API key de OpenRouter configurada (variable de entorno OPENROUTER_API_KEY)."));

        enviar("/api/asistente/mensajes", "{\"mensaje\":\"hola\"}", true)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("IA_SIN_API_KEY"))
                .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("OPENROUTER_API_KEY")));
    }

    @Test
    void falloDelProveedorResponde502() throws Exception {
        when(proveedorIa.completar(any())).thenThrow(new ProveedorIaException("El proveedor de IA no está disponible en este momento."));

        enviar("/api/asistente/mensajes", "{\"mensaje\":\"hola\"}", true)
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.codigo").value("IA_NO_DISPONIBLE"));
    }

    @Test
    void mensajeVacioOCuerpoInvalidoResponde400() throws Exception {
        enviar("/api/asistente/mensajes", "{\"mensaje\":\"  \"}", true)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
        enviar("/api/asistente/mensajes", "no es json", true).andExpect(status().isBadRequest());
        enviar("/api/asistente/mensajes", "{\"mensaje\":\"hola\",\"publicacionId\":999999}", true)
                .andExpect(status().isBadRequest());
    }

    @Test
    void sinTokenCsrfLaPeticionSeRechaza() throws Exception {
        enviar("/api/asistente/mensajes", "{\"mensaje\":\"hola\"}", false).andExpect(status().isForbidden());
        enviar("/api/recomendaciones", "{\"huespedes\":2}", false).andExpect(status().isForbidden());
    }

    @Test
    void recomendacionesOrdenaPorCoincidenciaYExigeUnaPreferencia() throws Exception {
        enviar("/api/recomendaciones", "{\"huespedes\":2}", true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hayCoincidencias").value(true))
                .andExpect(jsonPath("$.mensaje").doesNotExist())
                .andExpect(jsonPath("$.recomendaciones[0].puntaje").isNumber())
                .andExpect(jsonPath("$.recomendaciones[0].publicacion.titulo").exists())
                .andExpect(jsonPath("$.recomendaciones[0].desglose[0].criterio").value("Capacidad"));
        enviar("/api/recomendaciones", "{}", true).andExpect(status().isBadRequest());
    }

    @Test
    void recomendacionesAvisaCuandoNingunInmuebleCumpleLasPreferencias() throws Exception {
        // ningún inmueble sembrado aloja a 50 huéspedes
        enviar("/api/recomendaciones", "{\"huespedes\":50}", true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hayCoincidencias").value(false))
                .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("No hay suficientes inmuebles")))
                .andExpect(jsonPath("$.recomendaciones.length()").value(org.hamcrest.Matchers.lessThanOrEqualTo(3)));
    }
}
