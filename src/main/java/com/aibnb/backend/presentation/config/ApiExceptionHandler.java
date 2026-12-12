package com.aibnb.backend.presentation.config;

import com.aibnb.backend.application.ai.ProveedorIaException;
import com.aibnb.backend.application.ai.ProveedorIaNoConfiguradoException;
import com.aibnb.backend.presentation.controller.AsistenteApiController;
import com.aibnb.backend.presentation.controller.RecomendacionApiController;
import java.util.concurrent.RejectedExecutionException;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

/** Traduce los errores de la API JSON a {@code {codigo, mensaje}}; el front muestra el mensaje tal cual. */
@RestControllerAdvice(assignableTypes = {AsistenteApiController.class, RecomendacionApiController.class})
public class ApiExceptionHandler {

    public record ErrorApi(String codigo, String mensaje) {
    }

    @ExceptionHandler(ProveedorIaNoConfiguradoException.class)
    public ResponseEntity<ErrorApi> sinApiKey(ProveedorIaNoConfiguradoException ex) {
        return responder(HttpStatus.SERVICE_UNAVAILABLE, "IA_SIN_API_KEY", ex.getMessage());
    }

    @ExceptionHandler(ProveedorIaException.class)
    public ResponseEntity<ErrorApi> proveedorNoDisponible(ProveedorIaException ex) {
        return responder(HttpStatus.BAD_GATEWAY, "IA_NO_DISPONIBLE", ex.getMessage());
    }

    /** Todos los hilos del asistente están ocupados y la cola está llena. */
    @ExceptionHandler({TaskRejectedException.class, RejectedExecutionException.class})
    public ResponseEntity<ErrorApi> asistenteOcupado(RuntimeException ex) {
        return responder(HttpStatus.SERVICE_UNAVAILABLE, "IA_OCUPADO",
                "El asistente está atendiendo muchas consultas. Inténtalo de nuevo en unos instantes.");
    }

    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<ErrorApi> consultaDemasiadoLarga(AsyncRequestTimeoutException ex) {
        return responder(HttpStatus.SERVICE_UNAVAILABLE, "IA_NO_DISPONIBLE",
                "El asistente tardó demasiado en responder. Inténtalo de nuevo.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorApi> solicitudInvalida(IllegalArgumentException ex) {
        return responder(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorApi> cuerpoIlegible(HttpMessageNotReadableException ex) {
        return responder(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", "El cuerpo de la solicitud no es válido.");
    }

    private static ResponseEntity<ErrorApi> responder(HttpStatus estado, String codigo, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorApi(codigo, mensaje));
    }
}
