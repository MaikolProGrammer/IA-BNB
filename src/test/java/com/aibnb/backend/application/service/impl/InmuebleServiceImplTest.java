package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.ImagenInmuebleRespuestaDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleActualizarDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleCrearDto;
import com.aibnb.backend.application.dto.inmueble.InmuebleRespuestaDto;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class InmuebleServiceImplTest {

    @Autowired
    private InmuebleServiceImpl inmuebleService;

    @Autowired
    private EntityManager entityManager;

    // Variables dinámicas para almacenar los IDs reales de la base de datos H2
    private Long cuentaUsuarioIdSeeded;
    private Long inmuebleIdSeeded;
    private Long imagenIdSeeded;
    private Long municipioIdSeeded;
    private Long tipoInmuebleIdSeeded;
    private Long comodidadIdSeeded;

    @BeforeEach
    void setUp() {
        // 1. Obtenemos el ID real de un Tipo de Inmueble del CSV
        tipoInmuebleIdSeeded = entityManager.createQuery("SELECT t.id FROM TipoInmueble t", Long.class)
                .setMaxResults(1).getSingleResult();

        // 2. Obtenemos el ID real de un Municipio del CSV
        municipioIdSeeded = entityManager.createQuery("SELECT m.id FROM Municipio m", Long.class)
                .setMaxResults(1).getSingleResult();

        // 3. Obtenemos el ID real de una Comodidad del CSV
        comodidadIdSeeded = entityManager.createQuery("SELECT c.id FROM Comodidad c", Long.class)
                .setMaxResults(1).getSingleResult();

        // 4. Obtenemos el ID real del Inmueble precargado y su Arrendador
        // (CuentaUsuario) asociado
        Object[] inmuebleYUsuario = entityManager.createQuery(
                "SELECT i.id, i.arrendador.id FROM Inmueble i WHERE i.eliminadoEn IS NULL", Object[].class)
                .setMaxResults(1).getSingleResult();

        inmuebleIdSeeded = (Long) inmuebleYUsuario[0];
        cuentaUsuarioIdSeeded = (Long) inmuebleYUsuario[1];

        // 5. Obtenemos el ID real de una Imagen de forma SEGURA (sin lanzar excepción
        // si no existe)
        imagenIdSeeded = entityManager.createQuery(
                "SELECT img.id FROM ImagenInmueble img WHERE img.inmueble.id = :inmuebleId", Long.class)
                .setParameter("inmuebleId", inmuebleIdSeeded)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    @Test
    void crear_DebeGuardarInmuebleYRetornarDto_UsandoRelacionesDelCSV() {
        InmuebleCrearDto nuevoInmueble = new InmuebleCrearDto(
                tipoInmuebleIdSeeded,
                municipioIdSeeded,
                "Nueva Propiedad 123",
                new BigDecimal("6.2442"),
                new BigDecimal("-75.5812"),
                4, 2, 3, 2,
                new BigDecimal("75.5"),
                Set.of(comodidadIdSeeded),
                List.of(new ImagenInmuebleCrearDto("http://img.com/nueva.jpg", 1, true)));

        InmuebleRespuestaDto resultado = inmuebleService.crear(cuentaUsuarioIdSeeded, nuevoInmueble);

        assertNotNull(resultado.id());
        assertEquals("Nueva Propiedad 123", resultado.direccion());
    }

    @Test
    void obtenerPorId_DebeRetornarInmueble_UsandoRegistroDelCSV() {
        InmuebleRespuestaDto consultado = inmuebleService.obtenerPorId(inmuebleIdSeeded);

        assertNotNull(consultado);
        assertEquals(inmuebleIdSeeded, consultado.id());
        assertFalse(consultado.direccion().isEmpty());
    }

    @Test
    void listarPorArrendador_DebeRetornarPaginado_UsandoRegistrosDelCSV() {
        Page<InmuebleRespuestaDto> pagina = inmuebleService.listarPorArrendador(cuentaUsuarioIdSeeded,
                PageRequest.of(0, 10));

        assertNotNull(pagina);
        assertFalse(pagina.isEmpty(), "El CSV debería haberle asignado al menos un inmueble a este arrendador");
    }

    @Test
    void actualizar_DebeModificarDatosYRetornarDto_EnRegistroDelCSV() {
        InmuebleActualizarDto updateDto = new InmuebleActualizarDto(
                tipoInmuebleIdSeeded,
                municipioIdSeeded,
                "Direccion Actualizada H2",
                new BigDecimal("10.0"),
                new BigDecimal("10.0"),
                10, 5, 5, 5,
                new BigDecimal("200.0"),
                Set.of(comodidadIdSeeded));

        InmuebleRespuestaDto actualizado = inmuebleService.actualizar(cuentaUsuarioIdSeeded, inmuebleIdSeeded,
                updateDto);

        assertNotNull(actualizado);
        assertEquals("Direccion Actualizada H2", actualizado.direccion());
        assertEquals(10, actualizado.maxHuespedes());
    }

    @Test
    void eliminar_DebeBorrarInmueble_DelCSV() {
        inmuebleService.eliminar(cuentaUsuarioIdSeeded, inmuebleIdSeeded);

        // Forzar sincronización con la BD para que el borrado lógico/físico se aplique
        // antes del assert
        entityManager.flush();
        entityManager.clear();

        assertThrows(RuntimeException.class, () -> {
            inmuebleService.obtenerPorId(inmuebleIdSeeded);
        });
    }

    @Test
    void agregarImagen_DebeAsignarImagenAlInmuebleDelCSV() {
        ImagenInmuebleCrearDto nuevaImgDto = new ImagenInmuebleCrearDto("http://img.com/extra.jpg", 99, false);

        ImagenInmuebleRespuestaDto imgGuardada = inmuebleService.agregarImagen(cuentaUsuarioIdSeeded, inmuebleIdSeeded,
                nuevaImgDto);

        assertNotNull(imgGuardada.id());
        assertEquals("http://img.com/extra.jpg", imgGuardada.url());
    }

    @Test
    void eliminarImagen_DebeQuitarImagenDeInmuebleDelCSV() {
        Inmueble inmueble = entityManager.createQuery(
                "SELECT i FROM Inmueble i WHERE i.eliminadoEn IS NULL", Inmueble.class)
                .setMaxResults(1)
                .getSingleResult();

        Long inmuebleIdReal = inmueble.getId();
        Long cuentaUsuarioIdReal = inmueble.getArrendador().getCuentaUsuario().getId();

        ImagenInmuebleRespuestaDto imagenCreada = inmuebleService.agregarImagen(
                inmuebleIdReal,
                cuentaUsuarioIdReal,
                new ImagenInmuebleCrearDto(
                        "https://idtidfeeqduoxfminjbq.supabase.co/storage/v1/object/public/images/1af99be9-4c7c-4db5-ab9c-608c32e8d7e4.jpg",
                        1,
                        false));


        // TODO: Revisar orden en que afecta la transaccion, estan invertidos y funciona :(
        inmuebleService.eliminarImagen(inmuebleIdReal, cuentaUsuarioIdReal, imagenCreada.id());

        entityManager.flush();
        entityManager.clear();

        InmuebleRespuestaDto consultado = inmuebleService.obtenerPorId(inmuebleIdReal);

        boolean imagenSigueExistiendo = consultado.imagenes().stream()
                .anyMatch(img -> img.id().equals(imagenCreada.id()));

        assertFalse(imagenSigueExistiendo);
    }
}