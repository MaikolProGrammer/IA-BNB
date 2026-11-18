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
@org.springframework.transaction.annotation.Transactional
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

        // cada cuenta de prueba (admin y user) tiene al menos su inmueble publicado
        assertThat(publicacionRepository.findAll()).hasSizeGreaterThanOrEqualTo(2)
                .allMatch(p -> p.getEstado() == EstadoPublicacion.PUBLICADA);
        assertThat(publicacionRepository.findAll())
                .extracting(p -> p.getInmueble().getArrendador().getCuentaUsuario().getCorreo())
                .contains("admin@system.com", "user@system.com");
        assertThat(inmuebleComodidadRepository.count()).isPositive();
    }

    @Autowired com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository arrendadorRepository;
    @Autowired com.aibnb.backend.infrastructure.persistence.repository.ContactoArrendadorRepository contactoRepository;
    @Autowired com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository inmuebleRepository;
    @Autowired com.aibnb.backend.infrastructure.persistence.repository.ImagenInmuebleRepository imagenRepository;

    /** Las 3 cuentas de prueba quedan "completas": perfil, contactos (uno principal) e inmuebles con galería. */
    @Test
    void lasTresCuentasDePruebaTienenPerfilContactosEInmueblesCompletos() {
        for (String correo : new String[]{"admin@system.com", "user@system.com", "giancacola@gmail.com"}) {
            var cuenta = cuentaUsuarioRepository.findByCorreo(correo).orElseThrow();
            var arrendador = arrendadorRepository.findByCuentaUsuarioId(cuenta.getId()).orElseThrow();
            assertThat(arrendador.getBiografia()).as("biografía de " + correo).isNotBlank();

            var contactos = contactoRepository.findByArrendadorId(arrendador.getId());
            assertThat(contactos).as("contactos de " + correo).hasSizeGreaterThanOrEqualTo(2);
            assertThat(contactos.stream().filter(c -> c.isEsPrincipal())).as("un solo principal en " + correo).hasSize(1);

            var inmuebles = inmuebleRepository.findAll().stream()
                    .filter(i -> i.getArrendador().getId().equals(arrendador.getId())).toList();
            assertThat(inmuebles).as("inmuebles de " + correo).isNotEmpty();
            for (var i : inmuebles) {
                var imagenes = imagenRepository.findByInmuebleIdOrderByPosicionAsc(i.getId());
                assertThat(imagenes).as("galería de " + i.getDireccion()).hasSizeGreaterThanOrEqualTo(2);
                assertThat(imagenes.stream().filter(img -> img.isEsPortada())).as("una sola portada").hasSize(1);
                assertThat(imagenes).allMatch(img -> img.getUrl().startsWith("http"));
                assertThat(i.getComodidades()).as("comodidades").isNotEmpty();
            }
        }
    }
}
