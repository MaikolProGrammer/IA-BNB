package com.aibnb.backend.presentation.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aibnb.backend.application.dto.asistente.ConsultaAsistenteDto;
import com.aibnb.backend.application.dto.asistente.RespuestaAsistenteDto;
import com.aibnb.backend.application.service.AsistenteService;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

/** NFR-02: el hilo que atiende la petición no se bloquea mientras el proveedor de IA responde. */
class AsistenteApiControllerTest {

    private static final ConsultaAsistenteDto CONSULTA = new ConsultaAsistenteDto("hola", List.of(), null, null);

    @Test
    void devuelveAlInstanteMientrasElProveedorSigueTrabajando() throws Exception {
        CountDownLatch proveedorLento = new CountDownLatch(1);
        AsistenteService servicio = mock(AsistenteService.class);
        when(servicio.responder(any())).thenAnswer(inv -> {
            proveedorLento.await(10, TimeUnit.SECONDS);
            return new RespuestaAsistenteDto("lista");
        });
        var executor = Executors.newFixedThreadPool(2);
        try {
            var controlador = new AsistenteApiController(servicio, executor);

            long inicio = System.nanoTime();
            CompletableFuture<RespuestaAsistenteDto> futuro = controlador.responder(CONSULTA);
            long milisegundos = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);

            assertFalse(futuro.isDone(), "el proveedor aún no ha respondido");
            assertTrue(milisegundos < 1000, "el controlador no debe esperar al proveedor: " + milisegundos + " ms");

            proveedorLento.countDown();
            assertEquals("lista", futuro.get(5, TimeUnit.SECONDS).respuesta());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void losErroresDelServicioLlegaranAlManejadorComoFalloDelFuturo() {
        AsistenteService servicio = mock(AsistenteService.class);
        when(servicio.responder(any())).thenThrow(new IllegalArgumentException("mensaje vacío"));
        var executor = Executors.newSingleThreadExecutor();
        try {
            var futuro = new AsistenteApiController(servicio, executor).responder(CONSULTA);

            var ex = assertThrows(ExecutionException.class, () -> futuro.get(5, TimeUnit.SECONDS));
            assertInstanceOf(IllegalArgumentException.class, ex.getCause());
        } finally {
            executor.shutdownNow();
        }
    }
}
