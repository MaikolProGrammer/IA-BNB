package com.aibnb.backend.infrastructure.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.aibnb.backend.application.dto.publicacion.PublicacionFiltroDto;
import com.aibnb.backend.infrastructure.persistence.entity.*;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class PersistenciaRepositoryTests {

    @Autowired RolRepository rolRepository;
    @Autowired CuentaUsuarioRepository cuentaUsuarioRepository;
    @Autowired TipoDocumentoRepository tipoDocumentoRepository;
    @Autowired ArrendadorRepository arrendadorRepository;
    @Autowired DepartamentoRepository departamentoRepository;
    @Autowired MunicipioRepository municipioRepository;
    @Autowired TipoInmuebleRepository tipoInmuebleRepository;
    @Autowired ComodidadRepository comodidadRepository;
    @Autowired InmuebleRepository inmuebleRepository;
    @Autowired InmuebleComodidadRepository inmuebleComodidadRepository;
    @Autowired PublicacionRepository publicacionRepository;
    @Autowired EntityManager em;

    Arrendador arrendador;
    Inmueble inmueble;
    Publicacion publicacion;
    Departamento departamento;
    Comodidad wifi;

    @BeforeEach
    void datos() {
        Rol rol = new Rol();
        rol.setNombre("ARRENDADOR");
        rolRepository.save(rol);

        CuentaUsuario cuenta = new CuentaUsuario();
        cuenta.setRol(rol);
        cuenta.setCorreo("ana@example.com");
        cuenta.setHashContrasena("hash");
        cuentaUsuarioRepository.save(cuenta);

        TipoDocumento cc = new TipoDocumento();
        cc.setCodigo("CC");
        cc.setNombre("Cédula de ciudadanía");
        tipoDocumentoRepository.save(cc);

        arrendador = new Arrendador();
        arrendador.setCuentaUsuario(cuenta);
        arrendador.setTipoDocumento(cc);
        arrendador.setNumeroDocumento("123");
        arrendador.setNombres("Ana");
        arrendador.setApellidos("Pérez");
        arrendadorRepository.save(arrendador);

        departamento = new Departamento();
        departamento.setCodigoDane("13");
        departamento.setNombre("Bolívar");
        departamentoRepository.save(departamento);

        Municipio municipio = new Municipio();
        municipio.setDepartamento(departamento);
        municipio.setCodigoDane("13001");
        municipio.setNombre("Cartagena");
        municipioRepository.save(municipio);

        TipoInmueble casa = new TipoInmueble();
        casa.setCodigo("CASA");
        casa.setNombre("Casa");
        tipoInmuebleRepository.save(casa);

        wifi = new Comodidad();
        wifi.setCodigo("WIFI");
        wifi.setNombre("Wifi");
        comodidadRepository.save(wifi);

        inmueble = new Inmueble();
        inmueble.setArrendador(arrendador);
        inmueble.setTipoInmueble(casa);
        inmueble.setMunicipio(municipio);
        inmueble.setDireccion("Calle 1");
        inmueble.setMaxHuespedes(4);
        inmueble.setHabitaciones(2);
        inmueble.setCamas(2);
        inmueble.setBanos(1);
        inmuebleRepository.save(inmueble);
        inmuebleComodidadRepository.save(new InmuebleComodidad(inmueble, wifi));

        publicacion = new Publicacion();
        publicacion.setInmueble(inmueble);
        publicacion.setTitulo("Casa frente al mar");
        publicacion.setDescripcion("Hermosa casa");
        publicacion.setPrecioPorNoche(new BigDecimal("300000"));
        publicacion.setEstado(EstadoPublicacion.PUBLICADA);
        publicacionRepository.saveAndFlush(publicacion);
    }

    @Test
    void consultasDerivadasFuncionan() {
        assertThat(cuentaUsuarioRepository.findByCorreo("ana@example.com")).isPresent();
        assertThat(arrendadorRepository.findByCuentaUsuarioId(arrendador.getCuentaUsuario().getId())).isPresent();
        assertThat(inmuebleRepository.findByArrendadorId(arrendador.getId(), PageRequest.of(0, 10))).hasSize(1);
        assertThat(inmuebleRepository.findByIdAndArrendadorId(inmueble.getId(), 999L)).isEmpty();
        assertThat(inmuebleComodidadRepository.findByInmuebleId(inmueble.getId())).hasSize(1);
        assertThat(publicacionRepository.findByIdAndEstado(publicacion.getId(), EstadoPublicacion.BORRADOR)).isEmpty();
        assertThat(publicacion.getCreadoEn()).isNotNull();
        assertThat(publicacion.getActualizadoEn()).isNotNull();
    }

    @Test
    void busquedaConFiltros() {
        PageRequest pagina = PageRequest.of(0, 10);
        var todo = new PublicacionFiltroDto("mar", departamento.getId(), null, null,
                new BigDecimal("100000"), new BigDecimal("500000"), 4, 2, Set.of(wifi.getId()), null, null, null);
        assertThat(publicacionRepository.findAll(PublicacionSpecifications.conFiltro(todo), pagina)).hasSize(1);

        var sinResultado = new PublicacionFiltroDto("montaña", null, null, null, null, null, null, null, null, null, null, null);
        assertThat(publicacionRepository.findAll(PublicacionSpecifications.conFiltro(sinResultado), pagina)).isEmpty();

        var comodidadFaltante = new PublicacionFiltroDto(null, null, null, null, null, null, null, null, Set.of(wifi.getId(), 999L), null, null, null);
        assertThat(publicacionRepository.findAll(PublicacionSpecifications.conFiltro(comodidadFaltante), pagina)).isEmpty();
    }

    @Test
    void borradoLogicoOcultaInmuebleYSusPublicaciones() {
        // Sesión limpia, como en una petición nueva: los hijos no están cargados.
        em.flush();
        em.clear();
        inmuebleRepository.delete(inmuebleRepository.getReferenceById(inmueble.getId()));
        inmuebleRepository.flush();
        em.clear();

        assertThat(inmuebleRepository.findByIdAndArrendadorId(inmueble.getId(), arrendador.getId())).isEmpty();
        var sinFiltro = new PublicacionFiltroDto(null, null, null, null, null, null, null, null, null, null, null, null);
        assertThat(publicacionRepository.findAll(PublicacionSpecifications.conFiltro(sinFiltro), PageRequest.of(0, 10))).isEmpty();
    }
}
