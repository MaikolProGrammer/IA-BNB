package com.aibnb.backend.infrastructure.persistence.seeder;

import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.ComodidadRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleComodidadRepository;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.MunicipioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.RolRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoInmuebleRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Datos de prueba: dos cuentas, sus perfiles de arrendador y dos inmuebles publicados. */
@Component
@Order(2)
public class DatabaseSeeder implements CommandLineRunner {

    private final CuentaUsuarioRepository cuentaUsuarioRepository;
    private final RolRepository rolRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final ArrendadorRepository arrendadorRepository;
    private final TipoInmuebleRepository tipoInmuebleRepository;
    private final MunicipioRepository municipioRepository;
    private final ComodidadRepository comodidadRepository;
    private final InmuebleRepository inmuebleRepository;
    private final InmuebleComodidadRepository inmuebleComodidadRepository;
    private final PublicacionRepository publicacionRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(CuentaUsuarioRepository cuentaUsuarioRepository,
                          RolRepository rolRepository,
                          TipoDocumentoRepository tipoDocumentoRepository,
                          ArrendadorRepository arrendadorRepository,
                          TipoInmuebleRepository tipoInmuebleRepository,
                          MunicipioRepository municipioRepository,
                          ComodidadRepository comodidadRepository,
                          InmuebleRepository inmuebleRepository,
                          InmuebleComodidadRepository inmuebleComodidadRepository,
                          PublicacionRepository publicacionRepository,
                          PasswordEncoder passwordEncoder) {
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
        this.rolRepository = rolRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.arrendadorRepository = arrendadorRepository;
        this.tipoInmuebleRepository = tipoInmuebleRepository;
        this.municipioRepository = municipioRepository;
        this.comodidadRepository = comodidadRepository;
        this.inmuebleRepository = inmuebleRepository;
        this.inmuebleComodidadRepository = inmuebleComodidadRepository;
        this.publicacionRepository = publicacionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (cuentaUsuarioRepository.count() > 0) return;

        // Credenciales de prueba (el MVP solo tiene el rol ARRENDADOR)
        Arrendador arrendadorUno = crearArrendador(
                "admin@system.com", "Admin2026", "ARRENDADOR", "System", "Administrator", "1000000001");
        Arrendador arrendadorDos = crearArrendador(
                "user@system.com", "User2026", "ARRENDADOR", "Standard", "User", "1000000002");

        // Inmuebles y publicaciones de prueba (ambos en Bogotá D.C.)
        crearInmuebleConPublicacion(arrendadorDos, "CABANA", "Bogotá, Colombia", 4, 2, 2, 1,
                new BigDecimal("4.6097"), new BigDecimal("-74.0817"),
                "Cabaña Campestre en la Montaña",
                "Hermosa cabaña con vista panorámica y chimenea.",
                new BigDecimal("120000.00"), "CHIMENEA", "VISTA_PANORAMICA");

        crearInmuebleConPublicacion(arrendadorUno, "APARTAMENTO", "Bogotá, Colombia", 2, 1, 1, 1,
                new BigDecimal("4.7110"), new BigDecimal("-74.0721"),
                "Apartamento Moderno Zona Norte",
                "Estudio equipado cerca a centros comerciales.",
                new BigDecimal("85500.00"), "COCINA", "WIFI");
    }

    private Arrendador crearArrendador(String correo, String contrasena, String rol,
                                       String nombres, String apellidos, String numeroDocumento) {
        CuentaUsuario cuenta = new CuentaUsuario();
        cuenta.setRol(rolRepository.findByNombre(rol).orElseThrow());
        cuenta.setCorreo(correo);
        cuenta.setHashContrasena(passwordEncoder.encode(contrasena));
        cuentaUsuarioRepository.save(cuenta);

        Arrendador arrendador = new Arrendador();
        arrendador.setCuentaUsuario(cuenta);
        arrendador.setTipoDocumento(tipoDocumentoRepository.findByCodigo("CC").orElseThrow());
        arrendador.setNumeroDocumento(numeroDocumento);
        arrendador.setNombres(nombres);
        arrendador.setApellidos(apellidos);
        return arrendadorRepository.save(arrendador);
    }

    private void crearInmuebleConPublicacion(Arrendador arrendador, String tipo, String direccion,
                                             int maxHuespedes, int habitaciones, int camas, int banos,
                                             BigDecimal latitud, BigDecimal longitud,
                                             String titulo, String descripcion, BigDecimal precioPorNoche,
                                             String... comodidades) {
        Inmueble inmueble = new Inmueble();
        inmueble.setArrendador(arrendador);
        inmueble.setTipoInmueble(tipoInmuebleRepository.findByCodigo(tipo).orElseThrow());
        inmueble.setMunicipio(municipioRepository.findByCodigoDane("11001").orElseThrow());
        inmueble.setDireccion(direccion);
        inmueble.setLatitud(latitud);
        inmueble.setLongitud(longitud);
        inmueble.setMaxHuespedes(maxHuespedes);
        inmueble.setHabitaciones(habitaciones);
        inmueble.setCamas(camas);
        inmueble.setBanos(banos);
        inmuebleRepository.save(inmueble);

        for (String codigo : comodidades) {
            inmuebleComodidadRepository.save(new InmuebleComodidad(
                    inmueble, comodidadRepository.findByCodigo(codigo).orElseThrow()));
        }

        Publicacion publicacion = new Publicacion();
        publicacion.setInmueble(inmueble);
        publicacion.setTitulo(titulo);
        publicacion.setDescripcion(descripcion);
        publicacion.setPrecioPorNoche(precioPorNoche);
        publicacion.setMoneda("COP");
        publicacion.setEstado(EstadoPublicacion.PUBLICADA);
        publicacion.setPublicadaEn(Instant.now());
        publicacionRepository.save(publicacion);
    }
}
