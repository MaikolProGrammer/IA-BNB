package com.aibnb.backend.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.aibnb.backend.application.ai.MensajeIa;
import com.aibnb.backend.application.ai.ProveedorIaException;
import com.aibnb.backend.application.ai.ProveedorIaNoConfiguradoException;
import com.aibnb.backend.application.ai.RolMensaje;
import com.aibnb.backend.application.ai.SolicitudIa;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class OpenRouterProveedorIaTest {

    private static final String BASE = "https://openrouter.test/api/v1";
    private static final SolicitudIa SOLICITUD = new SolicitudIa("sé amable",
            List.of(new MensajeIa(RolMensaje.USUARIO, "hola"), new MensajeIa(RolMensaje.ASISTENTE, "buenas"),
                    new MensajeIa(RolMensaje.USUARIO, "¿qué hay?")));

    private MockRestServiceServer servidor;

    private OpenRouterProveedorIa proveedor(String apiKey) {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        return new OpenRouterProveedorIa(apiKey, BASE, builder);
    }

    @Test
    void sinApiKeyFallaSinLlamarALaRed() {
        for (String key : new String[] {null, "", "   "}) {
            var proveedor = proveedor(key);
            var ex = assertThrows(ProveedorIaNoConfiguradoException.class, () -> proveedor.completar(SOLICITUD));
            assertTrue(ex.getMessage().contains("OPENROUTER_API_KEY"));
            servidor.verify(); // no se esperaba ninguna petición
        }
    }

    @Test
    void enviaModeloMensajesYCabeceraBearerYDevuelveElContenido() {
        var proveedor = proveedor("sk-prueba");
        servidor.expect(requestTo(BASE + "/chat/completions"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer sk-prueba"))
                .andExpect(jsonPath("$.model").value("deepseek/deepseek-v4.1-flash-1017"))
                .andExpect(jsonPath("$.max_tokens").value(600))
                .andExpect(jsonPath("$.messages[0].role").value("system"))
                .andExpect(jsonPath("$.messages[0].content").value("sé amable"))
                .andExpect(jsonPath("$.messages[1].role").value("user"))
                .andExpect(jsonPath("$.messages[2].role").value("assistant"))
                .andExpect(jsonPath("$.messages[3].content").value("¿qué hay?"))
                .andRespond(withSuccess("""
                        {"id":"x","choices":[{"index":0,"message":{"role":"assistant","content":"  Hay 2 inmuebles. "}}],
                         "usage":{"total_tokens":10}}""", MediaType.APPLICATION_JSON));

        assertEquals("Hay 2 inmuebles.", proveedor.completar(SOLICITUD).contenido());
        servidor.verify();
    }

    @Test
    void ignoraLasComillasQueTraeUnArchivoEnv() {
        var proveedor = proveedor("'sk-prueba'");
        servidor.expect(requestTo(BASE + "/chat/completions"))
                .andExpect(header("Authorization", "Bearer sk-prueba"))
                .andRespond(withSuccess("{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}", MediaType.APPLICATION_JSON));

        assertEquals("ok", proveedor.completar(SOLICITUD).contenido());
        servidor.verify();
    }

    @Test
    void traduceLosErroresHttpAMensajesParaElUsuario() {
        assertEstado(HttpStatus.UNAUTHORIZED, "API key");
        assertEstado(HttpStatus.PAYMENT_REQUIRED, "crédito");
        assertEstado(HttpStatus.TOO_MANY_REQUESTS, "demasiadas solicitudes");
        assertEstado(HttpStatus.NOT_FOUND, "modelo");
        assertEstado(HttpStatus.INTERNAL_SERVER_ERROR, "no está disponible");
    }

    private void assertEstado(HttpStatus estado, String fragmento) {
        var proveedor = proveedor("sk-prueba");
        servidor.expect(requestTo(BASE + "/chat/completions")).andRespond(withStatus(estado));
        var ex = assertThrows(ProveedorIaException.class, () -> proveedor.completar(SOLICITUD));
        assertFalse(ex instanceof ProveedorIaNoConfiguradoException);
        assertTrue(ex.getMessage().toLowerCase().contains(fragmento.toLowerCase()), ex.getMessage());
        assertFalse(ex.getMessage().contains("sk-prueba"));
    }

    @Test
    void respuestaSinContenidoEsUnError() {
        var proveedor = proveedor("sk-prueba");
        servidor.expect(requestTo(BASE + "/chat/completions"))
                .andRespond(withSuccess("{\"choices\":[]}", MediaType.APPLICATION_JSON));

        assertThrows(ProveedorIaException.class, () -> proveedor.completar(SOLICITUD));
    }
}
