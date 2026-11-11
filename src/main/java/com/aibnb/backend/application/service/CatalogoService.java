package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.DepartamentoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;

import java.util.List;

public interface CatalogoService {
    List<DepartamentoDto> listarDepartamentos();
    List<MunicipioDto> listarMunicipiosPorDepartamento(Long departamentoId);
    List<CatalogoDto> listarTiposInmueble();
    List<CatalogoDto> listarComodidades();
    List<CatalogoDto> listarTiposContacto();
    List<CatalogoDto> listarTiposDocumento();
}