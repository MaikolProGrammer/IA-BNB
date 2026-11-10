package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest // Levanta toda tu aplicación, incluyendo la conexión a H2 y la carga de los CSVs
@Transactional  // Fundamental: revierte los cambios (rollback) después de cada @Test para dejar la base de datos limpia
class ArrendadorServiceImplTest {

    @Autowired
    private ArrendadorServiceImpl arrendadorService; // Spring inyecta la instancia REAL, nada de simulaciones

    @Test
    void obtenerPerfilPublico_DebeRetornarDatosReales_CuandoElIdExiste() {
        // 1. Arrange: Tu DatabaseSeeder inserta el primer arrendador (ID 1) con el nombre "System"
        Long idPrueba = 1L; 

        // 2. Act: Llamas al servicio.
        ArrendadorResumenDto resultado = arrendadorService.obtenerPerfilPublico(idPrueba);

        // 3. Assert: Validas que la respuesta coincida con los datos insertados por el seeder
        assertNotNull(resultado);
        
        // El nombre esperado es "System", no el nombre de un archivo CSV
        assertEquals("System", resultado.nombres()); 
    }

    @Test
    void obtenerPerfilPublico_DebeLanzarExcepcion_CuandoArrendadorNoExiste() {
        // 1. Arrange: Un ID que sabes que no está en tus archivos de prueba
        Long idInexistente = 9999L; 

        // 2 & 3. Act & Assert: Verificas que tu lógica de negocio lance el error correcto
        RuntimeException excepcion = assertThrows(RuntimeException.class, () -> {
            arrendadorService.obtenerPerfilPublico(idInexistente);
        });

        assertEquals("Arrendador no encontrado", excepcion.getMessage());
    }
}