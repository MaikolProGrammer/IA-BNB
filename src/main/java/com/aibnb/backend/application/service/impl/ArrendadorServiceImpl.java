package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.arrendador.ArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.application.service.ArrendadorService;
import com.aibnb.backend.application.mapper.ArrendadorMapper;
import org.springframework.transaction.annotation.Transactional;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.entity.CuentaUsuario;
import com.aibnb.backend.infrastructure.persistence.entity.TipoDocumento;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;

import org.springframework.stereotype.Service;

@Service
public class ArrendadorServiceImpl implements ArrendadorService {

    private final ArrendadorRepository arrendadorRepository;
    private final ArrendadorMapper arrendadorMapper;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final CuentaUsuarioRepository cuentaUsuarioRepository;

    public ArrendadorServiceImpl(ArrendadorRepository arrendadorRepository, ArrendadorMapper arrendadorMapper,
            TipoDocumentoRepository tipoDocumentoRepository, CuentaUsuarioRepository cuentaUsuarioRepository) {
        this.arrendadorRepository = arrendadorRepository;
        this.arrendadorMapper = arrendadorMapper;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
    }

    @Override
    @Transactional
    public ArrendadorRespuestaDto crearPerfil(Long cuentaUsuarioId, ArrendadorCrearDto dto) {
        if (arrendadorRepository.findByCuentaUsuarioId(cuentaUsuarioId) != null) {
            throw new RuntimeException("El usuario ya tiene un perfil de arrendador registrado");
        }

        CuentaUsuario cuenta = cuentaUsuarioRepository.findById(cuentaUsuarioId)
                .orElseThrow(() -> new RuntimeException("Cuenta de usuario no encontrada"));

        TipoDocumento tipoDoc = tipoDocumentoRepository.findById(dto.tipoDocumentoId())
                .orElseThrow(() -> new RuntimeException("Tipo de documento no encontrado"));

        Arrendador arrendador = arrendadorMapper.toEntity(dto);
        arrendador.setCuentaUsuario(cuenta);
        arrendador.setTipoDocumento(tipoDoc);

        Arrendador guardado = arrendadorRepository.save(arrendador);
        return arrendadorMapper.toRespuestaDto(guardado);
    }

    @Override
    public ArrendadorRespuestaDto actualizarPerfil(Long id, ArrendadorActualizarDto dto) {
        // 1. Buscar
        Arrendador arrendador = arrendadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));

        // 2. Modificar con los datos que ENTRAN (ActualizarDto)
        arrendador.setNombres(dto.nombres());
        arrendador.setApellidos(dto.apellidos());
        arrendador.setNumeroDocumento(dto.numeroDocumento());
        arrendador.setUrlFotoPerfil(dto.urlFotoPerfil());
        arrendador.setBiografia(dto.biografia());

        Arrendador guardado = arrendadorRepository.save(arrendador);

        return arrendadorMapper.toRespuestaDto(guardado);
    }

    @Override
    public ArrendadorRespuestaDto obtenerPerfilCompleto(Long id) {
        Arrendador arrendador = arrendadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));

        return arrendadorMapper.toRespuestaDto(arrendador);
    }

    @Override
    public ArrendadorResumenDto obtenerPerfilPublico(Long id) {

        Arrendador arrendador = arrendadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));

        return arrendadorMapper.toResumenDto(arrendador);
    }
}