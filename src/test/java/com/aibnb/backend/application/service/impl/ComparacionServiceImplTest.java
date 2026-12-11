package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class ComparacionServiceImplTest {

    private final ComparacionServiceImpl service =
            new ComparacionServiceImpl(mock(PublicacionRepository.class));

    @Test
    void comparar_rechazaMenosDeDosPublicaciones() {
        assertThrows(IllegalArgumentException.class, () -> service.comparar(List.of(1L)));
    }

    @Test
    void comparar_rechazaMasDeCuatroPublicaciones() {
        assertThrows(IllegalArgumentException.class,
                () -> service.comparar(List.of(1L, 2L, 3L, 4L, 5L)));
    }

    @Test
    void comparar_rechazaIdsDuplicados() {
        assertThrows(IllegalArgumentException.class, () -> service.comparar(List.of(1L, 1L)));
    }
}
