package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta;
import com.aibnb.backend.infrastructure.persistence.entity.Rol;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;


import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ArrendadorServiceImplTest {

    @Autowired
    private ArrendadorServiceImpl arrendadorService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void obtenerPerfilPublico_DebeRetornarDatosReales_CuandoElIdExiste() {
        // el id del arrendador sembrado depende del orden del seeder: se busca por su correo
        Long idPrueba = entityManager.createQuery(
                "select a.id from Arrendador a where a.cuentaUsuario.correo = :c", Long.class)
                .setParameter("c", "admin@system.com").getSingleResult();

        ArrendadorResumenDto resultado = arrendadorService.obtenerPerfilPublico(idPrueba);

        assertNotNull(resultado);
        assertEquals("System", resultado.nombres()); 
    }

    @Test
    void obtenerPerfilPublico_DebeLanzarExcepcion_CuandoArrendadorNoExiste() {
        Long idInexistente = 9999L; 

        assertThrows(RuntimeException.class, () -> arrendadorService.obtenerPerfilPublico(idInexistente));
    }

    
}