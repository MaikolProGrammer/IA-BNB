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
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;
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
     * Carga el territorio completo desde los archivos oficiales (DANE) de {@code resources/seed}:
     * departamentos y municipios. Las "áreas no municipalizadas" (corregimientos departamentales)
     * se omiten porque no son municipios donde se pueda ubicar un inmueble.
     */
    private void sembrarTerritorio() {
        if (departamentoRepository.count() > 0) return;

        Map<String, Departamento> porCodigo = new LinkedHashMap<>();
        for (List<String> fila : leerCsv("seed/department.csv")) {
            Departamento d = new Departamento();
            d.setCodigoDane(fila.get(0));
            d.setNombre(formatearNombre(fila.get(2)));
            porCodigo.put(d.getCodigoDane(), departamentoRepository.save(d));
        }

        List<Municipio> municipios = new ArrayList<>();
        for (List<String> fila : leerCsv("seed/municipality.csv")) {
            if ("NON_MUNICIPALIZED_AREA".equals(fila.get(3))) continue;
            Departamento departamento = porCodigo.get(fila.get(1));
            if (departamento == null) continue;
            Municipio m = new Municipio();
            m.setDepartamento(departamento);
            m.setCodigoDane(fila.get(0));
            m.setNombre(formatearNombre(fila.get(2)));
            municipios.add(m);
        }
        municipioRepository.saveAll(municipios);
    }

    private static final Set<String> PARTICULAS = Set.of("de", "del", "la", "las", "los", "el", "y", "e", "en");

    /** "SAN JOSÉ DE CÚCUTA" -> "San José de Cúcuta" ("BOGOTÁ, D.C." -> "Bogotá, D.C."). */
    static String formatearNombre(String mayusculas) {
        String[] palabras = mayusculas.trim().toLowerCase(Locale.forLanguageTag("es-CO")).split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            String p = palabras[i];
            boolean sigla = p.matches("^[a-z](\\.[a-z])+\\.?,?$"); // d.c.
            if (i > 0 && PARTICULAS.contains(p)) {
                sb.append(' ').append(p);
            } else {
                sb.append(i > 0 ? " " : "").append(sigla ? p.toUpperCase(Locale.ROOT) : capitalizar(p));
            }
        }
        return sb.toString();
    }

    private static String capitalizar(String palabra) {
        // salta signos iniciales como "(" para capitalizar la primera letra real
        int k = 0;
        while (k < palabra.length() && !Character.isLetter(palabra.charAt(k))) k++;
        if (k >= palabra.length()) return palabra;
        return palabra.substring(0, k) + Character.toUpperCase(palabra.charAt(k)) + palabra.substring(k + 1);
    }

    /** CSV sencillo con cabecera y campos entre comillas dobles (p. ej. "BOGOTÁ, D.C."). */
    private static List<List<String>> leerCsv(String ruta) {
        List<List<String>> filas = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new ClassPathResource(ruta).getInputStream(), StandardCharsets.UTF_8))) {
            r.readLine(); // cabecera
            String linea;
            while ((linea = r.readLine()) != null) {
                if (linea.isBlank()) continue;
                List<String> campos = new ArrayList<>();
                StringBuilder actual = new StringBuilder();
                boolean entreComillas = false;
                for (char c : linea.toCharArray()) {
                    if (c == '"') entreComillas = !entreComillas;
                    else if (c == ',' && !entreComillas) { campos.add(actual.toString().trim()); actual.setLength(0); }
                    else actual.append(c);
                }
                campos.add(actual.toString().trim());
                filas.add(campos);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + ruta, e);
        }
        return filas;
    }
}
