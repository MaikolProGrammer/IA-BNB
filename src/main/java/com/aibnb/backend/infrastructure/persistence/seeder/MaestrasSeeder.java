package com.aibnb.backend.infrastructure.persistence.seeder;

import com.aibnb.backend.infrastructure.persistence.entity.Comodidad;
import com.aibnb.backend.infrastructure.persistence.entity.Departamento;
import com.aibnb.backend.infrastructure.persistence.entity.Municipio;
import com.aibnb.backend.infrastructure.persistence.entity.Rol;
import com.aibnb.backend.infrastructure.persistence.entity.TipoContacto;
import com.aibnb.backend.infrastructure.persistence.entity.TipoDocumento;
import com.aibnb.backend.infrastructure.persistence.entity.TipoInmueble;
import com.aibnb.backend.infrastructure.persistence.repository.ComodidadRepository;
import com.aibnb.backend.infrastructure.persistence.repository.DepartamentoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.MunicipioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.RolRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoContactoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoInmuebleRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga las tablas maestras (catálogos y organización territorial). Es idempotente:
 * cada tabla se llena solo si está vacía. Corre antes que {@link DatabaseSeeder}.
 */
@Component
@Order(1)
public class MaestrasSeeder implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final TipoContactoRepository tipoContactoRepository;
    private final TipoInmuebleRepository tipoInmuebleRepository;
    private final ComodidadRepository comodidadRepository;
    private final DepartamentoRepository departamentoRepository;
    private final MunicipioRepository municipioRepository;

    public MaestrasSeeder(RolRepository rolRepository,
                          TipoDocumentoRepository tipoDocumentoRepository,
                          TipoContactoRepository tipoContactoRepository,
                          TipoInmuebleRepository tipoInmuebleRepository,
                          ComodidadRepository comodidadRepository,
                          DepartamentoRepository departamentoRepository,
                          MunicipioRepository municipioRepository) {
        this.rolRepository = rolRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.tipoContactoRepository = tipoContactoRepository;
        this.tipoInmuebleRepository = tipoInmuebleRepository;
        this.comodidadRepository = comodidadRepository;
        this.departamentoRepository = departamentoRepository;
        this.municipioRepository = municipioRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        sembrarRoles();
        sembrarTiposDocumento();
        sembrarTiposContacto();
        sembrarTiposInmueble();
        sembrarComodidades();
        sembrarTerritorio();
    }

    private void sembrarRoles() {
        if (rolRepository.count() > 0) return;
        crearRol("ARRENDADOR", "Persona que publica y gestiona sus inmuebles");
        crearRol("ADMINISTRADOR", "Administra la plataforma");
    }

    private void crearRol(String nombre, String descripcion) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        rol.setDescripcion(descripcion);
        rolRepository.save(rol);
    }

    private void sembrarTiposDocumento() {
        if (tipoDocumentoRepository.count() > 0) return;
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("CC", "Cédula de ciudadanía");
        datos.put("CE", "Cédula de extranjería");
        datos.put("NIT", "Número de identificación tributaria");
        datos.put("PASAPORTE", "Pasaporte");
        datos.forEach((codigo, nombre) -> {
            TipoDocumento t = new TipoDocumento();
            t.setCodigo(codigo);
            t.setNombre(nombre);
            tipoDocumentoRepository.save(t);
        });
    }

    private void sembrarTiposContacto() {
        if (tipoContactoRepository.count() > 0) return;
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("TELEFONO", "Teléfono");
        datos.put("WHATSAPP", "WhatsApp");
        datos.put("CORREO", "Correo electrónico");
        datos.put("INSTAGRAM", "Instagram");
        datos.forEach((codigo, nombre) -> {
            TipoContacto t = new TipoContacto();
            t.setCodigo(codigo);
            t.setNombre(nombre);
            tipoContactoRepository.save(t);
        });
    }

    private void sembrarTiposInmueble() {
        if (tipoInmuebleRepository.count() > 0) return;
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("CASA", "Casa");
        datos.put("APARTAMENTO", "Apartamento");
        datos.put("FINCA", "Finca");
        datos.put("CABANA", "Cabaña");
        datos.put("HABITACION", "Habitación");
        datos.forEach((codigo, nombre) -> {
            TipoInmueble t = new TipoInmueble();
            t.setCodigo(codigo);
            t.setNombre(nombre);
            tipoInmuebleRepository.save(t);
        });
    }

    private void sembrarComodidades() {
        if (comodidadRepository.count() > 0) return;
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("WIFI", "Wifi");
        datos.put("PISCINA", "Piscina");
        datos.put("PARQUEADERO", "Parqueadero");
        datos.put("COCINA", "Cocina equipada");
        datos.put("CHIMENEA", "Chimenea");
        datos.put("VISTA_PANORAMICA", "Vista panorámica");
        datos.put("ADMITE_MASCOTAS", "Admite mascotas");
        datos.put("AIRE_ACONDICIONADO", "Aire acondicionado");
        datos.forEach((codigo, nombre) -> {
            Comodidad c = new Comodidad();
            c.setCodigo(codigo);
            c.setNombre(nombre);
            comodidadRepository.save(c);
        });
    }

    /**
     * Los 32 departamentos y Bogotá D.C. con su código DANE, más las capitales
     * departamentales como municipios. La carga completa de los ~1.100 municipios
     * queda pendiente (idealmente desde el archivo oficial del DANE).
     */
    private void sembrarTerritorio() {
        if (departamentoRepository.count() > 0) return;
        // código DANE del departamento -> {nombre, nombre de la capital}; la capital es el municipio XX001
        String[][] datos = {
            {"05", "Antioquia", "Medellín"}, {"08", "Atlántico", "Barranquilla"},
            {"11", "Bogotá D.C.", "Bogotá D.C."}, {"13", "Bolívar", "Cartagena de Indias"},
            {"15", "Boyacá", "Tunja"}, {"17", "Caldas", "Manizales"},
            {"18", "Caquetá", "Florencia"}, {"19", "Cauca", "Popayán"},
            {"20", "Cesar", "Valledupar"}, {"23", "Córdoba", "Montería"},
            {"27", "Chocó", "Quibdó"}, {"41", "Huila", "Neiva"},
            {"44", "La Guajira", "Riohacha"}, {"47", "Magdalena", "Santa Marta"},
            {"50", "Meta", "Villavicencio"}, {"52", "Nariño", "Pasto"},
            {"54", "Norte de Santander", "Cúcuta"}, {"63", "Quindío", "Armenia"},
            {"66", "Risaralda", "Pereira"}, {"68", "Santander", "Bucaramanga"},
            {"70", "Sucre", "Sincelejo"}, {"73", "Tolima", "Ibagué"},
            {"76", "Valle del Cauca", "Cali"}, {"81", "Arauca", "Arauca"},
            {"85", "Casanare", "Yopal"}, {"86", "Putumayo", "Mocoa"},
            {"88", "San Andrés y Providencia", "San Andrés"}, {"91", "Amazonas", "Leticia"},
            {"94", "Guainía", "Inírida"}, {"95", "Guaviare", "San José del Guaviare"},
            {"97", "Vaupés", "Mitú"}, {"99", "Vichada", "Puerto Carreño"},
        };
        for (String[] fila : datos) {
            Departamento d = new Departamento();
            d.setCodigoDane(fila[0]);
            d.setNombre(fila[1]);
            departamentoRepository.save(d);

            Municipio m = new Municipio();
            m.setDepartamento(d);
            m.setCodigoDane(fila[0] + "001");
            m.setNombre(fila[2]);
            municipioRepository.save(m);
        }
        // Cundinamarca (25) no tiene su capital como municipio propio: es Bogotá D.C.
        Departamento cundinamarca = new Departamento();
        cundinamarca.setCodigoDane("25");
        cundinamarca.setNombre("Cundinamarca");
        departamentoRepository.save(cundinamarca);
    }
}
