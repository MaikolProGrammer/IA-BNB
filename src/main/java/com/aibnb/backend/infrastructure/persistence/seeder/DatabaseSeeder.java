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
import java.util.List;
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
            "https://idtidfeeqduoxfminjbq.supabase.co/storage/v1/object/public/images/f9824fbb-c9ae-4f7a-984b-7f189fce5afa_web.webp";
    private static final String IMG_LAGUNA_TOTA =
            "https://idtidfeeqduoxfminjbq.supabase.co/storage/v1/object/public/images/232ef294-78db-4590-99fb-a0ae000511d9_web.webp";
    private static final String IMG_GARAGOA =
            "https://ovalens.app/assets/sample/sample-2.jpg";

    // Galerías adicionales (Unsplash): interiores para el apartamento y paisajes/cabañas para las cabañas
    private static final String IMG_HABITACION = "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?w=1200&q=80";
    private static final String IMG_COCINA_ABIERTA = "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=1200&q=80";
    private static final String IMG_LAGO_CABANA = "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?w=1200&q=80";
    private static final String IMG_MONTANAS = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=1200&q=80";
    private static final String IMG_APTO_SALON = "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=1200&q=80";
    private static final String IMG_APTO_SALA = "https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=1200&q=80";
    private static final String IMG_APTO_COCINA = "https://images.unsplash.com/photo-1484154218962-a197022b5858?w=1200&q=80";
    private static final String IMG_APTO_ESTAR = "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=1200&q=80";
    private static final String IMG_CABANA_ATARDECER = "https://images.unsplash.com/photo-1542718610-a1d656d1884c?w=1200&q=80";
    private static final String IMG_CABANA_BOSQUE = "https://images.unsplash.com/photo-1449158743715-0a90ebb6d2d8?w=1200&q=80";
    private static final String IMG_CASA_ROJA = "https://images.unsplash.com/photo-1518780664697-55e3ad937233?w=1200&q=80";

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
        Arrendador admin = crearArrendador(
                "admin@system.com",
                "Admin2026",
                "ARRENDADOR",
                "System",
                "Administrator",
                "1000000002",
                "Gestiona apartamentos amoblados en la zona norte de Bogotá, ideales para estadías cortas y viajes de trabajo."
        );
        agregarContacto(admin, "WHATSAPP", "300 111 22 33", true);
        agregarContacto(admin, "CORREO", "admin@system.com", false);

        // Segunda cuenta de prueba (user@system.com / User2026): dueña de una cabaña, para poder probar
        // que un arrendador no puede editar los inmuebles de otro.
        Arrendador usuarioPrueba = crearArrendador(
                "user@system.com",
                "User2026",
                "ARRENDADOR",
                "Standard",
                "User",
                "1000000003",
                "Anfitrión de cabañas campestres cerca de Bogotá: chimenea, vistas a la montaña y mucha tranquilidad."
        );
        agregarContacto(usuarioPrueba, "TELEFONO", "300 123 45 67", true);
        agregarContacto(usuarioPrueba, "WHATSAPP", "300 123 45 67", false);
        agregarContacto(usuarioPrueba, "CORREO", "user@system.com", false);

        // Municipios sembrados por MaestrasSeeder desde los CSV oficiales del DANE
        Municipio ricaurte = municipioRepository.findByCodigoDane("25612").orElseThrow();
        Municipio aquitania = municipioRepository.findByCodigoDane("15047").orElseThrow();
        Municipio garagoa = municipioRepository.findByCodigoDane("15299").orElseThrow();
        Municipio bogota = municipioRepository.findByCodigoDane("11001").orElseThrow();

        // 1. Rooftop Penthouse exclusivo en Ricaurte, Cundinamarca
        crearInmuebleConPublicacion(
                giancarlo, "APARTAMENTO", ricaurte,
                "Zona Exclusiva Peñalisa, Ricaurte, Cundinamarca",
                6, 3, 4, 3, new BigDecimal("160.0"),
                new BigDecimal("4.279700"), new BigDecimal("-74.771900"),
                "Rooftop Penthouse Exclusivo en Ricaurte",
                "Exclusivo rooftop penthouse ubicado en una zona lujosa de Ricaurte, Cundinamarca. Cuenta con terraza privada, vista panorámica y acceso a piscina.",
                new BigDecimal("420000.00"),
                List.of(IMG_RICAURTE, IMG_HABITACION, IMG_COCINA_ABIERTA),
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
                List.of(IMG_LAGUNA_TOTA, IMG_LAGO_CABANA),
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
                List.of(IMG_GARAGOA, IMG_MONTANAS),
                "VISTA_PANORAMICA", "COCINA", "WIFI");

        // 4. Inmuebles de las cuentas de prueba (Bogotá): apartamento de admin y cabaña de user
        crearInmuebleConPublicacion(
                admin, "APARTAMENTO", bogota,
                "Bogotá, Colombia",
                2, 1, 1, 1, new BigDecimal("45.0"),
                new BigDecimal("4.711000"), new BigDecimal("-74.072100"),
                "Apartamento Moderno Zona Norte",
                "Estudio equipado cerca a centros comerciales.",
                new BigDecimal("85500.00"),
                List.of(IMG_APTO_SALON, IMG_APTO_SALA, IMG_APTO_COCINA, IMG_APTO_ESTAR),
                "COCINA", "WIFI");

        crearInmuebleConPublicacion(
                usuarioPrueba, "CABANA", bogota,
                "Bogotá, Colombia",
                4, 2, 2, 1, new BigDecimal("70.0"),
                new BigDecimal("4.609700"), new BigDecimal("-74.081700"),
                "Cabaña Campestre en la Montaña",
                "Hermosa cabaña con vista panorámica y chimenea.",
                new BigDecimal("120000.00"),
                List.of(IMG_CABANA_ATARDECER, IMG_CABANA_BOSQUE, IMG_CASA_ROJA),
                "CHIMENEA", "VISTA_PANORAMICA");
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
                                             List<String> imagenes, String... comodidades) {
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

        // la primera imagen de la lista es la portada
        for (int i = 0; i < imagenes.size(); i++) {
            ImagenInmueble imagen = new ImagenInmueble();
            imagen.setInmueble(inmueble);
            imagen.setUrl(imagenes.get(i));
            imagen.setPosicion(i + 1);
            imagen.setEsPortada(i == 0);
            imagenInmuebleRepository.save(imagen);
        }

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