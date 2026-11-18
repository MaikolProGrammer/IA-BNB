package com.aibnb.backend.application.service;

import com.aibnb.backend.application.dto.arrendador.ArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ArrendadorRespuestaDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorActualizarDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorCrearDto;
import com.aibnb.backend.application.dto.arrendador.ContactoArrendadorRespuestaDto;
import java.util.List;
import com.aibnb.backend.application.dto.arrendador.ArrendadorResumenDto;

public interface ArrendadorService {

    ArrendadorRespuestaDto crearPerfil(Long cuentaUsuarioId, ArrendadorCrearDto dto);
    
    /** Perfil del arrendador dueño de la cuenta autenticada (nunca se recibe el id de otro arrendador). */
    ArrendadorRespuestaDto obtenerPerfilPropio(Long cuentaUsuarioId);

    /** Actualización parcial del perfil de la cuenta autenticada: lo que llega nulo no se modifica. */
    ArrendadorRespuestaDto actualizarPerfilPropio(Long cuentaUsuarioId, ArrendadorActualizarDto dto);

    // --- medios de contacto del arrendador de la cuenta autenticada (un arrendador tiene varios) ---

    List<ContactoArrendadorRespuestaDto> listarContactosPropios(Long cuentaUsuarioId);

    ContactoArrendadorRespuestaDto agregarContactoPropio(Long cuentaUsuarioId, ContactoArrendadorCrearDto dto);

    /** Solo si el contacto pertenece al arrendador de la cuenta; de lo contrario falla como "no encontrado". */
    ContactoArrendadorRespuestaDto actualizarContactoPropio(Long cuentaUsuarioId, Long contactoId,
            ContactoArrendadorActualizarDto dto);

    void eliminarContactoPropio(Long cuentaUsuarioId, Long contactoId);

    ArrendadorResumenDto obtenerPerfilPublico(Long id);
}