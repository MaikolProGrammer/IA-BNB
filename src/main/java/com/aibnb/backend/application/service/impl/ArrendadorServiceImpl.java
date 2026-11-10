package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.arrendador.ArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;
import com.aibnb.backend.application.service.ArrendadorService;
import com.aibnb.backend.application.mapper.ArrendadorMapper;
import com.aibnb.backend.infrastructure.persistence.entity.Arrendador;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import org.springframework.stereotype.Service;

@Service
public class ArrendadorServiceImpl implements ArrendadorService {

    private final ArrendadorRepository arrendadorRepository;
    private final ArrendadorMapper arrendadorMapper;

    public ArrendadorServiceImpl(ArrendadorRepository arrendadorRepository, ArrendadorMapper arrendadorMapper) {
        this.arrendadorRepository = arrendadorRepository;
        this.arrendadorMapper = arrendadorMapper;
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
        // (Faltaría la lógica para buscar el nuevo TipoDocumento si tipoDocumentoId cambió)

        // 3. Guardar
        Arrendador guardado = arrendadorRepository.save(arrendador);

        // 4. Retornar lo que SALE (RespuestaDto usando el mapper)
        return arrendadorMapper.toRespuestaDto(guardado);
    }

    @Override
    public ArrendadorRespuestaDto obtenerPerfilCompleto(Long id) {
        // 1. Buscamos el arrendador en la base de datos
        Arrendador arrendador = arrendadorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));
            
        // 2. Usamos el mapper para devolver el DTO con toda la información privada
        return arrendadorMapper.toRespuestaDto(arrendador);
    }

    @Override
    public ArrendadorResumenDto obtenerPerfilPublico(Long id) {
        // 1. Buscamos el arrendador en la base de datos
        Arrendador arrendador = arrendadorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));
            
        // 2. Usamos el mapper para devolver solo el DTO con la información pública
        return arrendadorMapper.toResumenDto(arrendador);
    }
}