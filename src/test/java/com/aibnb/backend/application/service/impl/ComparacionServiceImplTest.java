package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.mapper.ComparacionMapper;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComparacionServiceImplTest {

    private final PublicacionRepository publicacionRepository =
            mock(PublicacionRepository.class);

    private final ComparacionMapper comparacionMapper =
            mock(ComparacionMapper.class);

    private final ComparacionServiceImpl service =
            new ComparacionServiceImpl(publicacionRepository, comparacionMapper);

    private Publicacion crearPublicacion(Long id, EstadoPublicacion estado) {
        Publicacion publicacion = new Publicacion();
        publicacion.setId(id);
        publicacion.setTitulo("Inmueble " + id);
        publicacion.setEstado(estado);
        return publicacion;
    }

    @Test
    void comparar_rechazaMenosDeDosPublicaciones() {
        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L)));
    }

    @Test
    void comparar_rechazaMasDeCuatroPublicaciones() {
        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L, 2L, 3L, 4L, 5L)));
    }

    @Test
    void comparar_rechazaIdsDuplicados() {
        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L, 1L)));
    }

    @Test
    void comparar_rechazaIdsNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(Arrays.asList(1L, null)));
    }

    @Test
    void comparar_rechazaListaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(null));
    }

    @Test
    void comparar_aceptaDosPublicacionesValidas() {
        Publicacion primera = crearPublicacion(1L, EstadoPublicacion.PUBLICADA);
        Publicacion segunda = crearPublicacion(2L, EstadoPublicacion.PUBLICADA);

        when(publicacionRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(primera, segunda));

        var resultado = service.comparar(List.of(1L, 2L));

        assertEquals(2, resultado.size());
        verify(comparacionMapper).toDto(primera);
        verify(comparacionMapper).toDto(segunda);
    }

    @Test
    void comparar_conservaElOrdenSolicitado() {
        Publicacion primera = crearPublicacion(1L, EstadoPublicacion.PUBLICADA);
        Publicacion segunda = crearPublicacion(2L, EstadoPublicacion.PUBLICADA);

        when(publicacionRepository.findAllById(List.of(2L, 1L)))
                .thenReturn(List.of(primera, segunda));

        service.comparar(List.of(2L, 1L));

        InOrder orden = inOrder(comparacionMapper);
        orden.verify(comparacionMapper).toDto(segunda);
        orden.verify(comparacionMapper).toDto(primera);
    }

    @Test
    void comparar_rechazaPublicacionInexistente() {
        Publicacion primera = crearPublicacion(1L, EstadoPublicacion.PUBLICADA);

        when(publicacionRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(primera));

        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L, 2L)));

        verifyNoInteractions(comparacionMapper);
    }

    @Test
    void comparar_rechazaPublicacionNoPublicada() {
        Publicacion primera = crearPublicacion(1L, EstadoPublicacion.PUBLICADA);
        Publicacion segunda = crearPublicacion(2L, EstadoPublicacion.BORRADOR);

        when(publicacionRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(primera, segunda));

        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L, 2L)));

        verifyNoInteractions(comparacionMapper);
    }

    @Test
    void comparar_rechazaPublicacionEliminada() {
        Publicacion primera = crearPublicacion(1L, EstadoPublicacion.PUBLICADA);
        Publicacion segunda = crearPublicacion(2L, EstadoPublicacion.PUBLICADA);
        segunda.setEliminadoEn(Instant.now());

        when(publicacionRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(primera, segunda));

        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L, 2L)));

        verifyNoInteractions(comparacionMapper);
    }
}