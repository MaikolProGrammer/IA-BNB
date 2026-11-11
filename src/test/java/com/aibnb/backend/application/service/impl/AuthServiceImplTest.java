package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.autenticacion.CuentaUsuarioRespuestaDto;
import com.aibnb.backend.application.dto.autenticacion.InicioSesionDto;
import com.aibnb.backend.application.dto.autenticacion.RegistroArrendadorDto;
import com.aibnb.backend.application.dto.autenticacion.RespuestaAutenticacionDto;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AuthServiceImplTest {

    @Autowired
    private AuthServiceImpl authService;

    @Autowired
    private EntityManager entityManager;

    private CuentaUsuario cuentaSeeded;

    @BeforeEach
    void setUp() {
        cuentaSeeded = entityManager.createQuery(
                "SELECT c FROM CuentaUsuario c WHERE c.estado = com.aibnb.backend.infrastructure.persistence.entity.EstadoCuenta.ACTIVA", 
                CuentaUsuario.class)
                .setMaxResults(1)
                .getSingleResult();
    }

    @Test
    void iniciarSesion_ConCredencialesValidas_DebeRetornarRespuesta() {
        InicioSesionDto dto = new InicioSesionDto(cuentaSeeded.getCorreo(), cuentaSeeded.getHashContrasena());

        RespuestaAutenticacionDto respuesta = authService.iniciarSesion(dto);

        assertNotNull(respuesta);
        assertEquals("jwt-pendiente", respuesta.token());
        assertEquals(3600L, respuesta.expiraEnSegundos());
    }

    @Test
    void iniciarSesion_ConContrasenaIncorrecta_DebeLanzarExcepcion() {
        InicioSesionDto dto = new InicioSesionDto(cuentaSeeded.getCorreo(), "clave_incorrecta");

        assertThrows(RuntimeException.class, () -> authService.iniciarSesion(dto));
    }

    @Test
    void obtenerCuenta_ConIdValido_DebeRetornarDto() {
        CuentaUsuarioRespuestaDto dto = authService.obtenerCuenta(cuentaSeeded.getId());

        assertNotNull(dto);
        assertEquals(cuentaSeeded.getCorreo(), dto.correo());
    }

    @Test
    void registrarArrendador_ConDatosValidos_DebeCrearCuentaYPerfil() {
        ArrendadorCrearDto perfilDto = new ArrendadorCrearDto(
                1L, 
                "987654321", 
                "Nuevo", 
                "Arrendador", 
                "url_foto", 
                "biografia", 
                List.of()
        );
        RegistroArrendadorDto registroDto = new RegistroArrendadorDto(
                "nuevo@email.com", 
                "clave123", 
                perfilDto
        );

        CuentaUsuarioRespuestaDto respuesta = authService.registrarArrendador(registroDto);

        assertNotNull(respuesta);
        assertEquals("nuevo@email.com", respuesta.correo());
        assertNotNull(respuesta.id());

        Arrendador arrendadorCreado = entityManager.find(Arrendador.class, respuesta.id());
        assertNotNull(arrendadorCreado);
        assertEquals("987654321", arrendadorCreado.getNumeroDocumento());
        assertEquals("Nuevo", arrendadorCreado.getNombres());
    }

    @Test
    void registrarArrendador_ConCorreoExistente_DebeLanzarExcepcion() {
        ArrendadorCrearDto perfilDto = new ArrendadorCrearDto(
                1L, 
                "111111111", 
                "Test", 
                "Test", 
                "url", 
                "bio", 
                List.of()
        );
        RegistroArrendadorDto registroDto = new RegistroArrendadorDto(
                cuentaSeeded.getCorreo(), 
                "clave123", 
                perfilDto
        );

        assertThrows(RuntimeException.class, () -> authService.registrarArrendador(registroDto));
    }
}