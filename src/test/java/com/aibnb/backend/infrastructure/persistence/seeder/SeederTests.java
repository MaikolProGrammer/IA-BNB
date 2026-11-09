package com.aibnb.backend.infrastructure.persistence.seeder;

import static org.assertj.core.api.Assertions.assertThat;

import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest
class SeederTests {

    @Autowired CuentaUsuarioRepository cuentaUsuarioRepository;
    @Autowired PublicacionRepository publicacionRepository;
    @Autowired DepartamentoRepository departamentoRepository;
    @Autowired MunicipioRepository municipioRepository;
    @Autowired RolRepository rolRepository;
    @Autowired InmuebleComodidadRepository inmuebleComodidadRepository;

    @Test
    void cargaMaestrasYDatosDePrueba() {
        assertThat(rolRepository.count()).isEqualTo(1);
        assertThat(departamentoRepository.count()).isEqualTo(33);
        assertThat(municipioRepository.findByCodigoDane("11001")).isPresent();

        CuentaUsuario admin = cuentaUsuarioRepository.findByCorreo("admin@system.com").orElseThrow();
        assertThat(new BCryptPasswordEncoder().matches("Admin2026", admin.getHashContrasena())).isTrue();
        assertThat(cuentaUsuarioRepository.existsByCorreo("user@system.com")).isTrue();

        assertThat(publicacionRepository.findAll()).hasSize(2)
                .allMatch(p -> p.getEstado() == EstadoPublicacion.PUBLICADA);
        assertThat(inmuebleComodidadRepository.count()).isEqualTo(4);
    }
}
