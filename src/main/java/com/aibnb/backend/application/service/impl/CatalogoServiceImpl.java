package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.application.dto.catalogo.DepartamentoDto;
import com.aibnb.backend.application.dto.catalogo.MunicipioDto;
import com.aibnb.backend.application.mapper.CatalogoMapper;
import com.aibnb.backend.application.service.CatalogoService;
import com.aibnb.backend.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CatalogoServiceImpl implements CatalogoService {

    private final DepartamentoRepository departamentoRepository;
    private final MunicipioRepository municipioRepository;
    private final TipoInmuebleRepository tipoInmuebleRepository;
    private final ComodidadRepository comodidadRepository;
    private final TipoContactoRepository tipoContactoRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final CatalogoMapper catalogoMapper;

    public CatalogoServiceImpl(
            DepartamentoRepository departamentoRepository,
            MunicipioRepository municipioRepository,
            TipoInmuebleRepository tipoInmuebleRepository,
            ComodidadRepository comodidadRepository,
            TipoContactoRepository tipoContactoRepository,
            TipoDocumentoRepository tipoDocumentoRepository,
            CatalogoMapper catalogoMapper) {
        this.departamentoRepository = departamentoRepository;
        this.municipioRepository = municipioRepository;
        this.tipoInmuebleRepository = tipoInmuebleRepository;
        this.comodidadRepository = comodidadRepository;
        this.tipoContactoRepository = tipoContactoRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.catalogoMapper = catalogoMapper;
    }

    @Override
    public List<DepartamentoDto> listarDepartamentos() {
        return departamentoRepository.findAll().stream()
                .map(catalogoMapper::aDepartamentoDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<MunicipioDto> listarMunicipiosPorDepartamento(Long departamentoId) {
        return municipioRepository.findByDepartamentoIdOrderByNombreAsc(departamentoId).stream()
                .map(catalogoMapper::aMunicipioDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CatalogoDto> listarTiposInmueble() {
        return tipoInmuebleRepository.findAll().stream()
                .map(catalogoMapper::aCatalogoDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CatalogoDto> listarComodidades() {
        return comodidadRepository.findAll().stream()
                .map(catalogoMapper::aCatalogoDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CatalogoDto> listarTiposContacto() {
        return tipoContactoRepository.findAll().stream()
                .map(catalogoMapper::aCatalogoDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CatalogoDto> listarTiposDocumento() {
        return tipoDocumentoRepository.findAll().stream()
                .map(catalogoMapper::aCatalogoDto)
                .collect(Collectors.toList());
    }
}