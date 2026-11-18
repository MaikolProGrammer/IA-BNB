package com.aibnb.backend.infrastructure.persistence.seeder;

import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.entity.ContactoArrendador;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.EstadoPublicacion;
import com.aibnb.backend.infrastructure.persistence.entity.ImagenInmueble;
import com.aibnb.backend.infrastructure.persistence.entity.Inmueble;
import com.aibnb.backend.infrastructure.persistence.entity.InmuebleComodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.ComodidadRepository;
import com.aibnb.backend.infrastructure.persistence.repository.ContactoArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.ImagenInmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleComodidadRepository;
import com.aibnb.backend.infrastructure.persistence.repository.InmuebleRepository;
import com.aibnb.backend.infrastructure.persistence.repository.MunicipioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import com.aibnb.backend.infrastructure.persistence.repository.RolRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoContactoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoInmuebleRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga los datos operativos de prueba: cuentas de arrendador, medios de contacto
 * e inmuebles publicados. Corre después de {@link MaestrasSeeder}.
 */
@Component
@Order(2)
public class DatabaseSeeder implements CommandLineRunner {

    private static final String IMG_RICAURTE =
            "https://idtidfeeqduoxfminjbq.supabase.co/storage/v1/object/public/images/05cd0f0e-2ea3-4c8c-8b04-4b298e83fd20_web.webp";
    private static final String IMG_LAGUNA_TOTA =
            "https://idtidfeeqduoxfminjbq.supabase.co/storage/v1/object/public/images/91041f22-5979-4e7d-8e87-1892dd28709e_web.webp";
    private static final String IMG_GARAGOA =
            "https://ovalens.app/assets/sample/sample-2.jpg";

    private final CuentaUsuarioRepository cuentaUsuarioRepository;
    private final RolRepository rolRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final ArrendadorRepository arrendadorRepository;
    private final TipoContactoRepository tipoContactoRepository;
    private final ContactoArrendadorRepository contactoArrendadorRepository;
    private final TipoInmuebleRepository tipoInmuebleRepository;
    private final MunicipioRepository municipioRepository;
    private final ComodidadRepository comodidadRepository;
    private final InmuebleRepository inmuebleRepository;
    private final InmuebleComodidadRepository inmuebleComodidadRepository;
    private final ImagenInmuebleRepository imagenInmuebleRepository;
    private final PublicacionRepository publicacionRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(CuentaUsuarioRepository cuentaUsuarioRepository,
                          RolRepository rolRepository,
                          TipoDocumentoRepository tipoDocumentoRepository,
                          ArrendadorRepository arrendadorRepository,
                          TipoContactoRepository tipoContactoRepository,
                          ContactoArrendadorRepository contactoArrendadorRepository,
                          TipoInmuebleRepository tipoInmuebleRepository,
                          MunicipioRepository municipioRepository,
                          ComodidadRepository comodidadRepository,
                          InmuebleRepository inmuebleRepository,
                          InmuebleComodidadRepository inmuebleComodidadRepository,
                          ImagenInmuebleRepository imagenInmuebleRepository,
                          PublicacionRepository publicacionRepository,
                          PasswordEncoder passwordEncoder) {
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
        this.rolRepository = rolRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.arrendadorRepository = arrendadorRepository;
        this.tipoContactoRepository = tipoContactoRepository;
        this.contactoArrendadorRepository = contactoArrendadorRepository;
        this.tipoInmuebleRepository = tipoInmuebleRepository;
        this.municipioRepository = municipioRepository;
        this.comodidadRepository = comodidadRepository;
        this.inmuebleRepository = inmuebleRepository;
        this.inmuebleComodidadRepository = inmuebleComodidadRepository;
        this.imagenInmuebleRepository = imagenInmuebleRepository;
        this.publicacionRepository = publicacionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (cuentaUsuarioRepository.count() > 0) return;

        // Propietario principal (ID 1) sin foto de perfil (usa avatar por defecto)
        Arrendador giancarlo = crearArrendador(
                "giancacola@gmail.com",
                "Contraseña123",
                "ARRENDADOR",
                "Giancarlo",
                "Colapinto",
                "1000000001",
                "Empresario italiano residente en Colombia."
        );

        agregarContacto(giancarlo, "WHATSAPP", "320 67 67 67 7", true);
        agregarContacto(giancarlo, "TELEFONO", "320 67 67 67 7", false);
        agregarContacto(giancarlo, "CORREO", "giancacola@gmail.com", false);

        // Cuenta secundaria de respaldo
        crearArrendador(
                "admin@system.com",
                "Admin2026",
                "ARRENDADOR",
                "System",
                "Administrator",
                "1000000002",
                null
        );

        // Municipios sembrados por MaestrasSeeder desde los CSV oficiales del DANE
        Municipio ricaurte = municipioRepository.findByCodigoDane("25612").orElseThrow();
        Municipio aquitania = municipioRepository.findByCodigoDane("15047").orElseThrow();
        Municipio garagoa = municipioRepository.findByCodigoDane("15299").orElseThrow();

        // 1. Rooftop Penthouse exclusivo en Ricaurte, Cundinamarca
        crearInmuebleConPublicacion(
                giancarlo, "APARTAMENTO", ricaurte,
                "Zona Exclusiva Peñalisa, Ricaurte, Cundinamarca",
                6, 3, 4, 3, new BigDecimal("160.0"),
                new BigDecimal("4.279700"), new BigDecimal("-74.771900"),
                "Rooftop Penthouse Exclusivo en Ricaurte",
                "Exclusivo rooftop penthouse ubicado en una zona lujosa de Ricaurte, Cundinamarca. Cuenta con terraza privada, vista panorámica y acceso a piscina.",
                new BigDecimal("420000.00"),
                IMG_RICAURTE,
                "PISCINA", "WIFI", "COCINA", "VISTA_PANORAMICA");

        // 2. Cabaña con chimenea en la Laguna de Tota, Boyacá
        crearInmuebleConPublicacion(
                giancarlo, "CABANA", aquitania,
                "Laguna de Tota, Aquitania, Boyacá",
                4, 2, 2, 1, new BigDecimal("85.0"),
                new BigDecimal("5.545800"), new BigDecimal("-72.923600"),
                "Cabaña con Chimenea en la Laguna de Tota",
                "Acogedora cabaña con chimenea ubicada en la Laguna de Tota, Boyacá. Rodeada de naturaleza y con vista directa al lago.",
                new BigDecimal("195000.00"),
                IMG_LAGUNA_TOTA,
                "CHIMENEA", "VISTA_PANORAMICA", "COCINA", "WIFI");

        // 3. Cabaña en Vereda La Valvanera, Garagoa, Boyacá
        crearInmuebleConPublicacion(
                giancarlo, "CABANA", garagoa,
                "Vereda La Valvanera, Garagoa, Boyacá",
                5, 2, 3, 2, new BigDecimal("105.0"),
                new BigDecimal("5.082500"), new BigDecimal("-73.363600"),
                "Cabaña en Vereda La Valvanera, Garagoa",
                "Cabaña campestre ubicada en la vereda La Valvanera de Garagoa, Boyacá. Rodeada de montañas, naturaleza y paisajes tranquilos.",
                new BigDecimal("165000.00"),
                IMG_GARAGOA,
                "VISTA_PANORAMICA", "COCINA", "WIFI");
    }

    private Arrendador crearArrendador(String correo, String contrasena, String rol,
                                       String nombres, String apellidos, String numeroDocumento,
                                       String biografia) {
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
        arrendador.setBiografia(biografia);
        return arrendadorRepository.save(arrendador);
    }

    private void agregarContacto(Arrendador arrendador, String codigoTipo, String valor, boolean esPrincipal) {
        ContactoArrendador contacto = new ContactoArrendador();
        contacto.setArrendador(arrendador);
        contacto.setTipoContacto(tipoContactoRepository.findByCodigo(codigoTipo).orElseThrow());
        contacto.setValor(valor);
        contacto.setEsPrincipal(esPrincipal);
        contactoArrendadorRepository.save(contacto);
    }

    private void crearInmuebleConPublicacion(Arrendador arrendador, String tipoCodigo, Municipio municipio,
                                             String direccion, int maxHuespedes, int habitaciones,
                                             int camas, int banos, BigDecimal areaM2,
                                             BigDecimal latitud, BigDecimal longitud,
                                             String titulo, String descripcion, BigDecimal precioPorNoche,
                                             String urlPortada, String... comodidades) {
        Inmueble inmueble = new Inmueble();
        inmueble.setArrendador(arrendador);
        inmueble.setTipoInmueble(tipoInmuebleRepository.findByCodigo(tipoCodigo).orElseThrow());
        inmueble.setMunicipio(municipio);
        inmueble.setDireccion(direccion);
        inmueble.setLatitud(latitud);
        inmueble.setLongitud(longitud);
        inmueble.setMaxHuespedes(maxHuespedes);
        inmueble.setHabitaciones(habitaciones);
        inmueble.setCamas(camas);
        inmueble.setBanos(banos);
        inmueble.setAreaM2(areaM2);
        inmuebleRepository.save(inmueble);

        ImagenInmueble portada = new ImagenInmueble();
        portada.setInmueble(inmueble);
        portada.setUrl(urlPortada);
        portada.setPosicion(1);
        portada.setEsPortada(true);
        imagenInmuebleRepository.save(portada);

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