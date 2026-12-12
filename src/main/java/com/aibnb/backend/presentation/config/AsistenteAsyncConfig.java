package com.aibnb.backend.presentation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Pool de hilos propio del asistente de IA (NFR-02). La llamada al proveedor puede tardar decenas de
 * segundos; ejecutarla aquí libera el hilo de Tomcat y el catálogo, el mapa y los filtros siguen
 * respondiendo aunque el asistente esté lento o saturado.
 */
@Configuration
public class AsistenteAsyncConfig {

    /** NFR-02: 50 usuarios concurrentes. */
    static final int HILOS = 50;
    static final int COLA = 100;

    @Bean(name = "asistenteExecutor")
    public ThreadPoolTaskExecutor asistenteExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("asistente-");
        // el pool solo crece más allá del núcleo cuando se llena la cola, así que núcleo = máximo
        executor.setCorePoolSize(HILOS);
        executor.setMaxPoolSize(HILOS);
        executor.setQueueCapacity(COLA);
        executor.setAllowCoreThreadTimeOut(true);
        executor.setKeepAliveSeconds(60);
        return executor;
    }
}
