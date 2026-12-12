package com.aibnb.backend.infrastructure.ai;

import com.aibnb.backend.application.ai.MensajeIa;
import com.aibnb.backend.application.ai.ProveedorIa;
import com.aibnb.backend.application.ai.ProveedorIaException;
import com.aibnb.backend.application.ai.ProveedorIaNoConfiguradoException;
import com.aibnb.backend.application.ai.RespuestaIa;
import com.aibnb.backend.application.ai.RolMensaje;
import com.aibnb.backend.application.ai.SolicitudIa;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Implementación de {@link ProveedorIa} sobre la API de OpenRouter (formato compatible con OpenAI).
 * La API key viene de la variable de entorno {@code OPENROUTER_API_KEY} y se valida en cada llamada,
 * así la aplicación arranca aunque no esté definida.
 */
@Component
public class OpenRouterProveedorIa implements ProveedorIa {

    /** Modelo fijo para toda la aplicación. */
    static final String MODELO = "deepseek/deepseek-v4.1-flash-1017";

    private static final int MAX_TOKENS_RESPUESTA = 600;
    private static final Logger log = LoggerFactory.getLogger(OpenRouterProveedorIa.class);

    private final String apiKey;
    private final RestClient cliente;

    @Autowired
    public OpenRouterProveedorIa(
            @Value("${aibnb.ia.openrouter.api-key:}") String apiKey,
            @Value("${aibnb.ia.openrouter.base-url:https://openrouter.ai/api/v1}") String baseUrl) {
        this(apiKey, baseUrl, RestClient.builder().requestFactory(fabricaConTimeouts()));
    }

    /** Permite a las pruebas inyectar un builder (por ejemplo, ligado a un servidor simulado). */
    OpenRouterProveedorIa(String apiKey, String baseUrl, RestClient.Builder builder) {
        this.apiKey = sinComillas(apiKey);
        this.cliente = builder.baseUrl(baseUrl).build();
    }

    /** Un {@code .env} cargado como properties conserva las comillas del valor (CLAVE='abc'); se quitan. */
    private static String sinComillas(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        if (limpio.length() >= 2 && (limpio.charAt(0) == '\'' || limpio.charAt(0) == '"')
                && limpio.charAt(limpio.length() - 1) == limpio.charAt(0)) {
            limpio = limpio.substring(1, limpio.length() - 1).trim();
        }
        return limpio;
    }

    private static JdkClientHttpRequestFactory fabricaConTimeouts() {
        var fabrica = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        fabrica.setReadTimeout(Duration.ofSeconds(30));
        return fabrica;
    }

    @Override
    public RespuestaIa completar(SolicitudIa solicitud) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ProveedorIaNoConfiguradoException(
                    "El asistente no está disponible: no hay una API key de OpenRouter configurada "
                            + "(variable de entorno OPENROUTER_API_KEY).");
        }

        PeticionChat peticion = new PeticionChat(MODELO, mensajesDe(solicitud), MAX_TOKENS_RESPUESTA);
        RespuestaChat respuesta;
        try {
            respuesta = cliente.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(peticion)
                    .retrieve()
                    .body(RespuestaChat.class);
        } catch (RestClientResponseException ex) {
            log.warn("OpenRouter respondió con estado {}", ex.getStatusCode().value());
            throw new ProveedorIaException(mensajeParaEstado(ex.getStatusCode().value()), ex);
        } catch (RestClientException ex) {
            log.warn("No se pudo contactar a OpenRouter: {}", ex.getClass().getSimpleName());
            throw new ProveedorIaException(
                    "No se pudo contactar al proveedor de IA. Intenta de nuevo en unos instantes.", ex);
        }

        String contenido = respuesta == null || respuesta.choices() == null || respuesta.choices().isEmpty()
                || respuesta.choices().get(0).message() == null
                ? null
                : respuesta.choices().get(0).message().content();
        if (contenido == null || contenido.isBlank()) {
            throw new ProveedorIaException("El proveedor de IA devolvió una respuesta vacía.");
        }
        return new RespuestaIa(contenido.trim());
    }

    private static List<MensajeChat> mensajesDe(SolicitudIa solicitud) {
        List<MensajeChat> mensajes = new ArrayList<>();
        mensajes.add(new MensajeChat("system", solicitud.instruccionSistema()));
        for (MensajeIa mensaje : solicitud.mensajes()) {
            mensajes.add(new MensajeChat(
                    mensaje.rol() == RolMensaje.ASISTENTE ? "assistant" : "user", mensaje.contenido()));
        }
        return mensajes;
    }

    private static String mensajeParaEstado(int estado) {
        return switch (estado) {
            case 401, 403 -> "El proveedor de IA rechazó la API key configurada (inválida o sin permisos).";
            case 402 -> "La cuenta del proveedor de IA no tiene crédito suficiente.";
            case 429 -> "Hay demasiadas solicitudes al proveedor de IA. Intenta de nuevo en unos instantes.";
            case 400, 404 -> "El proveedor de IA no pudo procesar la solicitud (modelo no disponible o solicitud inválida).";
            default -> "El proveedor de IA no está disponible en este momento.";
        };
    }

    // ---- formato de la API de OpenRouter ----

    record PeticionChat(
            String model,
            List<MensajeChat> messages,
            @JsonProperty("max_tokens") int maxTokens) {
    }

    record MensajeChat(String role, String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RespuestaChat(List<Opcion> choices) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Opcion(MensajeChat message) {
    }
}
