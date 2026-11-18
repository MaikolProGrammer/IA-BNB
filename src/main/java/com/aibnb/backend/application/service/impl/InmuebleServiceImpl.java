package com.aibnb.backend.application.service.impl;

import com.aibnb.backend.application.dto.inmueble.*;
import com.aibnb.backend.application.mapper.InmuebleMapper;
import com.aibnb.backend.application.service.InmuebleService;
import com.aibnb.backend.infrastructure.persistence.entity.*;
import com.aibnb.backend.infrastructure.persistence.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InmuebleServiceImpl implements InmuebleService {

    private final InmuebleRepository inmuebleRepository;
    private final ArrendadorRepository arrendadorRepository;
    private final TipoInmuebleRepository tipoInmuebleRepository;
    private final MunicipioRepository municipioRepository;
    private final ComodidadRepository comodidadRepository;
    private final InmuebleComodidadRepository inmuebleComodidadRepository;
    private final ImagenInmuebleRepository imagenInmuebleRepository;
    private final InmuebleMapper inmuebleMapper;

    public InmuebleServiceImpl(
            InmuebleRepository inmuebleRepository,
            ArrendadorRepository arrendadorRepository,
            TipoInmuebleRepository tipoInmuebleRepository,
            MunicipioRepository municipioRepository,
            ComodidadRepository comodidadRepository,
            InmuebleComodidadRepository inmuebleComodidadRepository,
            ImagenInmuebleRepository imagenInmuebleRepository,
            InmuebleMapper inmuebleMapper) {
        this.inmuebleRepository = inmuebleRepository;
        this.arrendadorRepository = arrendadorRepository;
        this.tipoInmuebleRepository = tipoInmuebleRepository;
        this.municipioRepository = municipioRepository;
        this.comodidadRepository = comodidadRepository;
        this.inmuebleComodidadRepository = inmuebleComodidadRepository;
        this.imagenInmuebleRepository = imagenInmuebleRepository;
        this.inmuebleMapper = inmuebleMapper;
    }

    @Override
    @Transactional
    public InmuebleRespuestaDto crear(Long cuentaUsuarioId, InmuebleCrearDto dto) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        Municipio municipio = buscarMunicipio(dto.municipioId());
        TipoInmueble tipoInmueble = buscarTipoInmueble(dto.tipoInmuebleId());

        Inmueble inmueble = new Inmueble();
        inmueble.setArrendador(arrendador);
        inmueble.setMunicipio(municipio);
        inmueble.setTipoInmueble(tipoInmueble);
        inmueble.setDireccion(dto.direccion());
        inmueble.setLatitud(dto.latitud());
        inmueble.setLongitud(dto.longitud());
        inmueble.setMaxHuespedes(dto.maxHuespedes());
        inmueble.setHabitaciones(dto.habitaciones());
        inmueble.setCamas(dto.camas());
        inmueble.setBanos(dto.banos());
        inmueble.setAreaM2(dto.areaM2());

        if (dto.comodidadIds() != null && !dto.comodidadIds().isEmpty()) {
            List<InmuebleComodidad> comodidades = procesarComodidades(dto.comodidadIds(), inmueble);
            inmueble.setComodidades(comodidades);
        }

        if (dto.imagenes() != null && !dto.imagenes().isEmpty()) {
            List<ImagenInmueble> imagenes = dto.imagenes().stream().map(imgDto -> {
                ImagenInmueble img = new ImagenInmueble();
                img.setInmueble(inmueble);
                img.setUrl(imgDto.url());
                img.setPosicion(imgDto.posicion());
                img.setEsPortada(imgDto.esPortada());
                return img;
            }).collect(Collectors.toList());
            inmueble.setImagenes(imagenes);
        }

        Inmueble guardado = inmuebleRepository.save(inmueble);
        return inmuebleMapper.toRespuestaDto(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InmuebleRespuestaDto> listarPorArrendador(Long cuentaUsuarioId, Pageable pageable) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        return inmuebleRepository.findByArrendadorId(arrendador.getId(), pageable)
                .map(inmuebleMapper::toRespuestaDto);
    }

    @Override
    @Transactional(readOnly = true)
    public InmuebleRespuestaDto obtenerPropio(Long cuentaUsuarioId, Long inmuebleId) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        return inmuebleMapper.toRespuestaDto(obtenerInmuebleValidado(inmuebleId, arrendador.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public InmuebleRespuestaDto obtenerPorId(Long inmuebleId) {
        Inmueble inmueble = inmuebleRepository.findById(inmuebleId)
                .orElseThrow(() -> new RuntimeException("Inmueble no encontrado"));
                
        return inmuebleMapper.toRespuestaDto(inmueble);
    }

    @Override
    @Transactional
    public InmuebleRespuestaDto actualizar(Long cuentaUsuarioId, Long inmuebleId, InmuebleActualizarDto dto) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        Inmueble inmueble = obtenerInmuebleValidado(inmuebleId, arrendador.getId());

        inmueble.setMunicipio(buscarMunicipio(dto.municipioId()));
        inmueble.setTipoInmueble(buscarTipoInmueble(dto.tipoInmuebleId()));
        inmueble.setDireccion(dto.direccion());
        inmueble.setLatitud(dto.latitud());
        inmueble.setLongitud(dto.longitud());
        inmueble.setMaxHuespedes(dto.maxHuespedes());
        inmueble.setHabitaciones(dto.habitaciones());
        inmueble.setCamas(dto.camas());
        inmueble.setBanos(dto.banos());
        inmueble.setAreaM2(dto.areaM2());

        if (dto.comodidadIds() != null) {
            sincronizarComodidades(inmueble, dto.comodidadIds());
        }

        Inmueble guardado = inmuebleRepository.save(inmueble);
        return inmuebleMapper.toRespuestaDto(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long cuentaUsuarioId, Long inmuebleId) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        Inmueble inmueble = obtenerInmuebleValidado(inmuebleId, arrendador.getId());

        // Borrado lógico si la entidad soporta setEliminadoEn / suave
        // inmueble.setEliminadoEn(Instant.now());
        // inmuebleRepository.save(inmueble);
        
        inmuebleRepository.delete(inmueble);
    }

    @Override
    @Transactional
    public ImagenInmuebleRespuestaDto agregarImagen(Long cuentaUsuarioId, Long inmuebleId, ImagenInmuebleCrearDto dto) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        Inmueble inmueble = obtenerInmuebleValidado(inmuebleId, arrendador.getId());

        List<ImagenInmueble> existentes = imagenInmuebleRepository.findByInmuebleIdOrderByPosicionAsc(inmuebleId);
        // la primera imagen siempre es la portada; si esta lo pide, deja de serlo la anterior
        boolean portada = dto.esPortada() || existentes.isEmpty();
        if (portada) {
            existentes.forEach(i -> i.setEsPortada(false));
            imagenInmuebleRepository.saveAll(existentes);
        }

        ImagenInmueble imagen = new ImagenInmueble();
        imagen.setInmueble(inmueble);
        imagen.setUrl(dto.url());
        imagen.setPosicion(dto.posicion());
        imagen.setEsPortada(portada);

        ImagenInmueble guardada = imagenInmuebleRepository.save(imagen);
        return inmuebleMapper.toImagenDto(guardada);
    }

    @Override
    @Transactional
    public void actualizarImagen(Long cuentaUsuarioId, Long inmuebleId, Long imagenId, ImagenInmuebleActualizarDto dto) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        obtenerInmuebleValidado(inmuebleId, arrendador.getId());

        ImagenInmueble imagen = imagenInmuebleRepository.findByIdAndInmuebleId(imagenId, inmuebleId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada en este inmueble"));

        imagen.setPosicion(dto.posicion());
        imagen.setEsPortada(dto.esPortada());

        imagenInmuebleRepository.save(imagen);
    }

    @Override
    @Transactional
    public void eliminarImagen(Long cuentaUsuarioId, Long inmuebleId, Long imagenId) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        obtenerInmuebleValidado(inmuebleId, arrendador.getId());

        ImagenInmueble imagen = imagenInmuebleRepository.findByIdAndInmuebleId(imagenId, inmuebleId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada en este inmueble"));

        imagenInmuebleRepository.delete(imagen);

        // si se borró la portada, la primera imagen que quede pasa a serlo
        if (imagen.isEsPortada()) {
            imagenInmuebleRepository.findByInmuebleIdOrderByPosicionAsc(inmuebleId).stream()
                    .filter(i -> !i.getId().equals(imagenId))
                    .findFirst()
                    .ifPresent(i -> {
                        i.setEsPortada(true);
                        imagenInmuebleRepository.save(i);
                    });
        }
    }

    @Override
    @Transactional
    public void establecerPortada(Long cuentaUsuarioId, Long inmuebleId, Long imagenId) {
        Arrendador arrendador = buscarArrendadorPorCuenta(cuentaUsuarioId);
        obtenerInmuebleValidado(inmuebleId, arrendador.getId());

        // la imagen debe pertenecer a ESTE inmueble (evita usar el id de una imagen ajena)
        imagenInmuebleRepository.findByIdAndInmuebleId(imagenId, inmuebleId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada en este inmueble"));

        List<ImagenInmueble> imagenes = imagenInmuebleRepository.findByInmuebleIdOrderByPosicionAsc(inmuebleId);
        imagenes.forEach(i -> i.setEsPortada(i.getId().equals(imagenId)));
        imagenInmuebleRepository.saveAll(imagenes);
    }

    // --- Métodos Privados Auxiliares ---

    private Arrendador buscarArrendadorPorCuenta(Long cuentaUsuarioId) {
        return arrendadorRepository.findByCuentaUsuarioId(cuentaUsuarioId)
                .orElseThrow(() -> new RuntimeException("Perfil de arrendador no encontrado"));
    }

    private Municipio buscarMunicipio(Long id) {
        return municipioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Municipio no encontrado"));
    }

    private TipoInmueble buscarTipoInmueble(Long id) {
        return tipoInmuebleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de inmueble no encontrado"));
    }

    private Inmueble obtenerInmuebleValidado(Long inmuebleId, Long arrendadorId) {
        return inmuebleRepository.findByIdAndArrendadorId(inmuebleId, arrendadorId)
                .orElseThrow(() -> new RuntimeException("Inmueble no encontrado o no autorizado"));
    }

    /**
     * Deja las comodidades del inmueble exactamente en {@code deseadas}: quita las que sobran y agrega las que
     * faltan, tocando también la colección en memoria (borrar por consulta y volver a insertar dejaba
     * instancias eliminadas dentro de la colección y el guardado fallaba).
     */
    private void sincronizarComodidades(Inmueble inmueble, Set<Long> deseadas) {
        List<InmuebleComodidad> nuevas = procesarComodidades(deseadas, inmueble); // valida que existan
        List<InmuebleComodidad> actuales = inmueble.getComodidades();

        actuales.removeIf(ic -> {
            boolean sobra = !deseadas.contains(ic.getComodidad().getId());
            if (sobra) {
                inmuebleComodidadRepository.delete(ic);
            }
            return sobra;
        });

        Set<Long> yaTiene = actuales.stream().map(ic -> ic.getComodidad().getId()).collect(Collectors.toSet());
        for (InmuebleComodidad nueva : nuevas) {
            if (!yaTiene.contains(nueva.getComodidad().getId())) {
                actuales.add(inmuebleComodidadRepository.save(nueva));
            }
        }
    }

    private List<InmuebleComodidad> procesarComodidades(Set<Long> comodidadIds, Inmueble inmueble) {
        
        List<Comodidad> comodidades = comodidadRepository.findAllById(comodidadIds);
        
        if (comodidades.size() != comodidadIds.size()) {
            throw new RuntimeException("Una o más comodidades especificadas no existen");
        }

        return comodidades.stream()
                .map(comodidad -> new InmuebleComodidad(inmueble, comodidad))
                .collect(Collectors.toList());
    }
}