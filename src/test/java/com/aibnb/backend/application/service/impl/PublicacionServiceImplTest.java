package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.publicacion.PublicacionActualizarDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionCrearDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionDetalleDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionFiltroDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionRespuestaDto;
import com.aibnb.backend.application.dto.publicacion.PublicacionResumenDto;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PublicacionServiceImplTest {

    @Autowired
    private PublicacionServiceImpl publicacionService;

    @Autowired
    private EntityManager entityManager;

    // Variables dinámicas para almacenar los IDs reales de la base de datos H2
    private Long cuentaUsuarioIdSeeded;
    private Long publicacionIdSeeded;
    
    // Variables para probar la creación (requiere un inmueble sin publicación previa)
    private Long cuentaUsuarioSinPubIdSeeded;
    private Long inmuebleSinPubIdSeeded;

    @BeforeEach
    void setUp() {
        // Obtenemos la Publicación existente, el ID de su dueño y el ID de su inmueble
        Object[] publicacionInfo = entityManager.createQuery(
                "SELECT p.id, p.inmueble.arrendador.cuentaUsuario.id, p.inmueble.id FROM Publicacion p WHERE p.eliminadoEn IS NULL AND p.estado = :estado", Object[].class)
                .setParameter("estado", EstadoPublicacion.PUBLICADA)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Debe haber al menos una publicación en el CSV"));

        publicacionIdSeeded = (Long) publicacionInfo[0];
        cuentaUsuarioIdSeeded = (Long) publicacionInfo[1];
        
        // Reutilizamos estas variables para el test de creación
        inmuebleSinPubIdSeeded = (Long) publicacionInfo[2];
        cuentaUsuarioSinPubIdSeeded = (Long) publicacionInfo[1];
    }

    @Test
    void crear_DebeGuardarPublicacionYRetornarDto_UsandoRelacionesDelCSV() {
        // 1. Liberamos el inmueble SOLO para este test eliminando su publicación actual.
        // Como el test es @Transactional, esto no afectará a los demás tests (hará rollback).
        entityManager.createQuery("DELETE FROM Publicacion p WHERE p.inmueble.id = :inmuebleId")
                .setParameter("inmuebleId", inmuebleSinPubIdSeeded)
                .executeUpdate();
        entityManager.flush();
        entityManager.clear();

        // 2. Ahora que el inmueble está libre, probamos la creación
        PublicacionCrearDto nuevaPublicacion = new PublicacionCrearDto(
                inmuebleSinPubIdSeeded,
                "Hermosa Cabaña de Prueba",
                "Descripción detallada de la prueba en H2",
                new BigDecimal("150000.00"),
                "COP"
        );

        PublicacionRespuestaDto resultado = publicacionService.crear(cuentaUsuarioSinPubIdSeeded, nuevaPublicacion);

        assertNotNull(resultado.id());
        assertEquals("Hermosa Cabaña de Prueba", resultado.titulo());
        assertEquals(EstadoPublicacion.BORRADOR, resultado.estado());
    }

    @Test
    void obtenerPorIdYArrendador_DebeRetornarPublicacion_UsandoRegistroDelCSV() {
        assertNotNull(publicacionIdSeeded, "Se requiere una publicación en el CSV");

        PublicacionRespuestaDto consultado = publicacionService.obtenerPorIdYArrendador(cuentaUsuarioIdSeeded, publicacionIdSeeded);

        assertNotNull(consultado);
        assertEquals(publicacionIdSeeded, consultado.id());
        assertFalse(consultado.titulo().isEmpty());
    }

    @Test
    void listarPorArrendador_DebeRetornarPaginado_UsandoRegistrosDelCSV() {
        assertNotNull(cuentaUsuarioIdSeeded, "Se requiere un arrendador con publicaciones en el CSV");

        Page<PublicacionRespuestaDto> pagina = publicacionService.listarPorArrendador(cuentaUsuarioIdSeeded, PageRequest.of(0, 10));

        assertNotNull(pagina);
        assertFalse(pagina.isEmpty(), "El CSV debería haberle asignado al menos una publicación a este arrendador");
    }

    @Test
    void actualizar_DebeModificarDatosYRetornarDto_EnRegistroDelCSV() {
        assertNotNull(publicacionIdSeeded, "Se requiere una publicación en el CSV");

        PublicacionActualizarDto updateDto = new PublicacionActualizarDto(
                "Título Actualizado H2",
                "Descripción actualizada",
                new BigDecimal("200000.00"),
                "COP",
                EstadoPublicacion.PUBLICADA
        );

        PublicacionRespuestaDto actualizado = publicacionService.actualizar(cuentaUsuarioIdSeeded, publicacionIdSeeded, updateDto);

        assertNotNull(actualizado);
        assertEquals("Título Actualizado H2", actualizado.titulo());
        assertEquals(new BigDecimal("200000.00"), actualizado.precioPorNoche());
    }

    @Test
    void eliminar_DebeBorrarPublicacion_DelCSV() {
        assertNotNull(publicacionIdSeeded, "Se requiere una publicación en el CSV");

        publicacionService.eliminar(cuentaUsuarioIdSeeded, publicacionIdSeeded);

        // Forzar sincronización con la BD para que el borrado lógico se aplique antes del assert
        entityManager.flush();
        entityManager.clear();

        assertThrows(RuntimeException.class, () -> {
            publicacionService.obtenerPorIdYArrendador(cuentaUsuarioIdSeeded, publicacionIdSeeded);
        });
    }

    @Test
    void buscar_DebeRetornarPaginadoSegunFiltro_UsandoRegistrosDelCSV() {
        // Filtramos por un rango de precio amplio para asegurarnos de que la consulta funcione
        PublicacionFiltroDto filtro = new PublicacionFiltroDto(
                null, null, null, null,
                new BigDecimal("1.0"), new BigDecimal("999999999.0"),
                null, null, null, null, null, null
        );

        Page<PublicacionResumenDto> resultados = publicacionService.buscar(filtro, PageRequest.of(0, 10));

        assertNotNull(resultados);
        // Si el CSV tiene publicaciones activas (PUBLICADA), debe encontrar al menos una
        if (publicacionIdSeeded != null) {
            assertFalse(resultados.isEmpty());
        }
    }

    @Test
    void obtenerDetallePublico_DebeRetornarDetalle_SiPublicacionEstaPublicada() {
        assertNotNull(publicacionIdSeeded, "Se requiere una publicación (estado PUBLICADA) en el CSV");

        PublicacionDetalleDto detalle = publicacionService.obtenerDetallePublico(publicacionIdSeeded);

        assertNotNull(detalle);
        assertEquals(publicacionIdSeeded, detalle.id());
        assertNotNull(detalle.inmueble());
        assertNotNull(detalle.arrendador());
    }
}