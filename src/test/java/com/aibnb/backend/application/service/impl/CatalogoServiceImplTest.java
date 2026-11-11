package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.DepartamentoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CatalogoServiceImplTest {

    @Autowired
    private CatalogoServiceImpl catalogoService;

    @Autowired
    private EntityManager entityManager;

    private Long departamentoIdSeeded;

    @BeforeEach
    void setUp() {
        departamentoIdSeeded = entityManager.createQuery("SELECT d.id FROM Departamento d", Long.class)
                .setMaxResults(1)
                .getSingleResult();
    }

    @Test
    void listarDepartamentos_DebeRetornarListaDeDepartamentos_DelCSV() {
        List<DepartamentoDto> resultado = catalogoService.listarDepartamentos();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
    }

    @Test
    void listarMunicipiosPorDepartamento_DebeRetornarMunicipiosAsociados_DelCSV() {
        List<MunicipioDto> resultado = catalogoService.listarMunicipiosPorDepartamento(departamentoIdSeeded);

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
        assertTrue(resultado.stream().allMatch(m -> m.departamento().id().equals(departamentoIdSeeded)));
    }

    @Test
    void listarTiposInmueble_DebeRetornarListaDeTipos_DelCSV() {
        List<CatalogoDto> resultado = catalogoService.listarTiposInmueble();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
    }

    @Test
    void listarComodidades_DebeRetornarListaDeComodidades_DelCSV() {
        List<CatalogoDto> resultado = catalogoService.listarComodidades();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
    }

    @Test
    void listarTiposContacto_DebeRetornarListaDeTiposContacto_DelCSV() {
        List<CatalogoDto> resultado = catalogoService.listarTiposContacto();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
    }

    @Test
    void listarTiposDocumento_DebeRetornarListaDeTiposDocumento_DelCSV() {
        List<CatalogoDto> resultado = catalogoService.listarTiposDocumento();

        assertNotNull(resultado);
        assertFalse(resultado.isEmpty());
    }
}