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
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.catalogo.CatalogoDto;
import com.aibnb.backend.infrastructure.persistence.entity.ContactoArrendador;
import com.aibnb.backend.infrastructure.persistence.entity.TipoContacto;
import java.util.Comparator;
import java.util.List;
import com.aibnb.backend.infrastructure.persistence.repository.ArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.ContactoArrendadorRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoContactoRepository;
import com.aibnb.backend.infrastructure.persistence.repository.CuentaUsuarioRepository;
import com.aibnb.backend.infrastructure.persistence.repository.TipoDocumentoRepository;

import org.springframework.stereotype.Service;

@Service
public class ArrendadorServiceImpl implements ArrendadorService {

    private final ArrendadorRepository arrendadorRepository;
    private final ArrendadorMapper arrendadorMapper;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final CuentaUsuarioRepository cuentaUsuarioRepository;
    private final ContactoArrendadorRepository contactoArrendadorRepository;
    private final TipoContactoRepository tipoContactoRepository;
    private static final int MAX_CONTACTOS = 10;

    public ArrendadorServiceImpl(ArrendadorRepository arrendadorRepository, ArrendadorMapper arrendadorMapper,
            TipoDocumentoRepository tipoDocumentoRepository, CuentaUsuarioRepository cuentaUsuarioRepository,
            ContactoArrendadorRepository contactoArrendadorRepository, TipoContactoRepository tipoContactoRepository) {
        this.arrendadorRepository = arrendadorRepository;
        this.arrendadorMapper = arrendadorMapper;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.cuentaUsuarioRepository = cuentaUsuarioRepository;
        this.contactoArrendadorRepository = contactoArrendadorRepository;
        this.tipoContactoRepository = tipoContactoRepository;
    }

    @Override
    @Transactional
    public ArrendadorRespuestaDto crearPerfil(Long cuentaUsuarioId, ArrendadorCrearDto dto) {
        if (arrendadorRepository.findByCuentaUsuarioId(cuentaUsuarioId).isPresent()) {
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
    @Transactional(readOnly = true)
    public ArrendadorRespuestaDto obtenerPerfilPropio(Long cuentaUsuarioId) {
        return arrendadorMapper.toRespuestaDto(arrendadorDeCuenta(cuentaUsuarioId));
    }

    @Override
    @Transactional
    public ArrendadorRespuestaDto actualizarPerfilPropio(Long cuentaUsuarioId, ArrendadorActualizarDto dto) {
        // la propiedad se resuelve desde la cuenta autenticada: no existe forma de apuntar a otro perfil
        Arrendador arrendador = arrendadorDeCuenta(cuentaUsuarioId);

        if (dto.nombres() != null) arrendador.setNombres(dto.nombres());
        if (dto.apellidos() != null) arrendador.setApellidos(dto.apellidos());
        if (dto.numeroDocumento() != null) arrendador.setNumeroDocumento(dto.numeroDocumento());
        if (dto.tipoDocumentoId() != null) {
            arrendador.setTipoDocumento(tipoDocumentoRepository.findById(dto.tipoDocumentoId())
                    .orElseThrow(() -> new RuntimeException("Tipo de documento no encontrado")));
        }
        // foto y biografía: texto vacío = quitarla
        if (dto.urlFotoPerfil() != null) arrendador.setUrlFotoPerfil(dto.urlFotoPerfil().isBlank() ? null : dto.urlFotoPerfil());
        if (dto.biografia() != null) arrendador.setBiografia(dto.biografia().isBlank() ? null : dto.biografia());

        return arrendadorMapper.toRespuestaDto(arrendadorRepository.save(arrendador));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactoArrendadorRespuestaDto> listarContactosPropios(Long cuentaUsuarioId) {
        Arrendador arrendador = arrendadorDeCuenta(cuentaUsuarioId);
        return contactoArrendadorRepository.findByArrendadorId(arrendador.getId()).stream()
                .sorted(Comparator.comparing(ContactoArrendador::isEsPrincipal).reversed()
                        .thenComparing(ContactoArrendador::getId))
                .map(this::aDto).toList();
    }

    @Override
    @Transactional
    public ContactoArrendadorRespuestaDto agregarContactoPropio(Long cuentaUsuarioId, ContactoArrendadorCrearDto dto) {
        Arrendador arrendador = arrendadorDeCuenta(cuentaUsuarioId);
        List<ContactoArrendador> actuales = contactoArrendadorRepository.findByArrendadorId(arrendador.getId());
        if (actuales.size() >= MAX_CONTACTOS) {
            throw new RuntimeException("Puedes registrar máximo " + MAX_CONTACTOS + " medios de contacto");
        }
        ContactoArrendador c = new ContactoArrendador();
        c.setArrendador(arrendador);
        c.setTipoContacto(tipoContacto(dto.tipoContactoId()));
        c.setValor(dto.valor());
        // el primero siempre es el principal; si se pide principal, el anterior deja de serlo
        boolean principal = dto.esPrincipal() || actuales.isEmpty();
        if (principal) actuales.forEach(o -> o.setEsPrincipal(false));
        c.setEsPrincipal(principal);
        return aDto(contactoArrendadorRepository.save(c));
    }

    @Override
    @Transactional
    public ContactoArrendadorRespuestaDto actualizarContactoPropio(Long cuentaUsuarioId, Long contactoId,
            ContactoArrendadorActualizarDto dto) {
        Arrendador arrendador = arrendadorDeCuenta(cuentaUsuarioId);
        // la pertenencia se comprueba contra el arrendador de la cuenta: un contacto ajeno es "no encontrado"
        ContactoArrendador c = contactoArrendadorRepository.findByIdAndArrendadorId(contactoId, arrendador.getId())
                .orElseThrow(() -> new RuntimeException("Contacto no encontrado"));
        if (dto.tipoContactoId() != null) c.setTipoContacto(tipoContacto(dto.tipoContactoId()));
        if (dto.valor() != null) c.setValor(dto.valor());
        if (dto.esPrincipal() && !c.isEsPrincipal()) {
            contactoArrendadorRepository.findByArrendadorId(arrendador.getId())
                    .forEach(o -> o.setEsPrincipal(false));
            c.setEsPrincipal(true);
        }
        return aDto(contactoArrendadorRepository.save(c));
    }

    @Override
    @Transactional
    public void eliminarContactoPropio(Long cuentaUsuarioId, Long contactoId) {
        Arrendador arrendador = arrendadorDeCuenta(cuentaUsuarioId);
        ContactoArrendador c = contactoArrendadorRepository.findByIdAndArrendadorId(contactoId, arrendador.getId())
                .orElseThrow(() -> new RuntimeException("Contacto no encontrado"));
        boolean eraPrincipal = c.isEsPrincipal();
        contactoArrendadorRepository.delete(c);
        if (eraPrincipal) { // siempre que queden contactos, uno es el principal
            contactoArrendadorRepository.findByArrendadorId(arrendador.getId()).stream()
                    .filter(o -> !o.getId().equals(contactoId)).min(Comparator.comparing(ContactoArrendador::getId))
                    .ifPresent(o -> o.setEsPrincipal(true));
        }
    }

    private TipoContacto tipoContacto(Long id) {
        return tipoContactoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de contacto no encontrado"));
    }

    private ContactoArrendadorRespuestaDto aDto(ContactoArrendador c) {
        return new ContactoArrendadorRespuestaDto(c.getId(),
                new CatalogoDto(c.getTipoContacto().getId(), c.getTipoContacto().getCodigo(),
                        c.getTipoContacto().getNombre()),
                c.getValor(), c.isEsPrincipal());
    }

    private Arrendador arrendadorDeCuenta(Long cuentaUsuarioId) {
        return arrendadorRepository.findByCuentaUsuarioId(cuentaUsuarioId)
                .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));
    }

    @Override
    public ArrendadorResumenDto obtenerPerfilPublico(Long id) {

        Arrendador arrendador = arrendadorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Arrendador no encontrado"));

        return arrendadorMapper.toResumenDto(arrendador);
    }
}