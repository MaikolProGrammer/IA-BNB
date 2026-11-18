package com.aibnb.backend.infrastructure.persistence.seeder;

import static org.assertj.core.api.Assertions.assertThat;

import com.aibnb.backend.infrastructure.persistence.repository.DepartamentoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.MunicipioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** El catálogo territorial sale completo de los CSV (no solo una capital por departamento). */
@SpringBootTest
class TerritorioCompletoTest {

    @Autowired DepartamentoRepository departamentos;
    @Autowired MunicipioRepository municipios;

    @Test
    void cargaTodosLosDepartamentosYMunicipios() {
        assertThat(departamentos.count()).isEqualTo(33);
        assertThat(municipios.count()).isEqualTo(1104); // 1103 municipios + la isla de San Andrés; sin las 18 áreas no municipalizadas
    }

    @Test
    void cadaDepartamentoTieneVariosMunicipios() {
        departamentos.findAll().forEach(d -> {
            if (!d.getCodigoDane().equals("11") && !d.getCodigoDane().equals("88")) { // Bogotá y San Andrés son pequeños
                assertThat(municipios.findByDepartamentoIdOrderByNombreAsc(d.getId()))
                        .as("municipios de " + d.getNombre()).hasSizeGreaterThan(1);
            }
        });
    }

    @Test
    void antioquiaTieneSus125Municipios_ordenadosYConNombreLegible() {
        var antioquia = departamentos.findAll().stream().filter(d -> d.getCodigoDane().equals("05")).findFirst().orElseThrow();
        var lista = municipios.findByDepartamentoIdOrderByNombreAsc(antioquia.getId());
        assertThat(lista).hasSize(125);
        assertThat(lista).extracting("nombre").contains("Medellín", "Abejorral", "Santa Rosa de Osos");
        assertThat(lista).extracting("nombre").doesNotContain("MEDELLÍN");
    }

    @Test
    void nombresEspecialesQuedanBien() {
        assertThat(MaestrasSeeder.formatearNombre("BOGOTÁ, D.C.")).isEqualTo("Bogotá, D.C.");
        assertThat(MaestrasSeeder.formatearNombre("SAN JOSÉ DE CÚCUTA")).isEqualTo("San José de Cúcuta");
        assertThat(MaestrasSeeder.formatearNombre("EL ENCANTO")).isEqualTo("El Encanto");
        assertThat(MaestrasSeeder.formatearNombre("ARCHIPIÉLAGO DE SAN ANDRÉS, PROVIDENCIA Y SANTA CATALINA"))
                .isEqualTo("Archipiélago de San Andrés, Providencia y Santa Catalina");
        assertThat(municipios.findByCodigoDane("11001")).isPresent();
    }
}
