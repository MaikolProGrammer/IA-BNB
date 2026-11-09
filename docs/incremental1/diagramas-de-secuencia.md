# Diagramas de secuencia

Siguen la arquitectura por capas del proyecto: `presentation` (controller) → `application` (service) → `domain` / `infrastructure` (repository, security). Clases, métodos y endpoints están en español, igual que el modelo de datos.

## 1. Inicio de sesión

```mermaid
sequenceDiagram
    actor A as Arrendador
    participant C as AutenticacionController
    participant S as AutenticacionService
    participant R as CuentaUsuarioRepository
    participant J as ProveedorJwt

    A->>C: POST /autenticacion/iniciar-sesion {correo, contrasena}
    C->>S: iniciarSesion(InicioSesionDto)
    S->>R: buscarPorCorreo(correo)
    R-->>S: CuentaUsuario | vacío

    alt cuenta no encontrada
        S-->>C: CredencialesInvalidasException
        C-->>A: 401 No autorizado
    else cuenta encontrada
        S->>S: verificar hash de la contraseña
        alt contraseña incorrecta
            S-->>C: CredencialesInvalidasException
            C-->>A: 401 No autorizado
        else cuenta no ACTIVA
            S-->>C: CuentaDeshabilitadaException
            C-->>A: 403 Prohibido
        else credenciales válidas
            S->>R: actualizarUltimoAcceso(id)
            S->>J: generarToken(cuentaUsuarioId, rol)
            J-->>S: token
            S-->>C: RespuestaAutenticacionDto(token, expiraEn)
            C-->>A: 200 OK {token}
        end
    end
```

## 2. CRUD de inmuebles (Arrendador)

Todas las peticiones llevan `Authorization: Bearer <token>`; el filtro de seguridad resuelve el `arrendadorId` del usuario autenticado.

```mermaid
sequenceDiagram
    actor A as Arrendador
    participant F as FiltroAutenticacionJwt
    participant C as InmuebleController
    participant S as InmuebleService
    participant IR as InmuebleRepository
    participant AR as ArrendadorRepository

    A->>F: petición + Bearer token
    alt token inválido o expirado
        F-->>A: 401 No autorizado
    else token válido
        F->>C: petición (usuario autenticado)
    end

    rect rgb(235, 245, 255)
    Note over A,AR: Crear
    A->>C: POST /inmuebles {InmuebleCrearDto}
    C->>S: crear(cuentaUsuarioId, dto)
    S->>AR: buscarPorCuentaUsuarioId(cuentaUsuarioId)
    AR-->>S: Arrendador
    S->>IR: guardar(Inmueble)
    IR-->>S: Inmueble
    S-->>C: InmuebleRespuestaDto
    C-->>A: 201 Creado
    end

    rect rgb(240, 255, 240)
    Note over A,AR: Consultar
    A->>C: GET /inmuebles (los míos)
    C->>S: listarPorArrendador(cuentaUsuarioId, pagina)
    S->>IR: buscarPorArrendadorId(arrendadorId, pagina)
    IR-->>S: Page<Inmueble>
    S-->>C: Page<InmuebleRespuestaDto>
    C-->>A: 200 OK
    end

    rect rgb(255, 250, 235)
    Note over A,AR: Actualizar
    A->>C: PUT /inmuebles/{id} {InmuebleActualizarDto}
    C->>S: actualizar(cuentaUsuarioId, id, dto)
    S->>IR: buscarPorIdYArrendadorId(id, arrendadorId)
    alt no existe o no es el dueño
        IR-->>S: vacío
        S-->>C: NoEncontradoException
        C-->>A: 404 No encontrado
    else es el dueño
        IR-->>S: Inmueble
        S->>IR: guardar(Inmueble actualizado)
        S-->>C: InmuebleRespuestaDto
        C-->>A: 200 OK
    end
    end

    rect rgb(255, 240, 240)
    Note over A,AR: Eliminar (borrado lógico)
    A->>C: DELETE /inmuebles/{id}
    C->>S: eliminar(cuentaUsuarioId, id)
    S->>IR: buscarPorIdYArrendadorId(id, arrendadorId)
    IR-->>S: Inmueble | vacío
    S->>IR: eliminarLogicamente(id)
    Note right of IR: asigna eliminado_en
    S-->>C: void
    C-->>A: 204 Sin contenido
    end
```

## 3. Visitante: explorar, filtrar y contactar

No hay autenticación; el contacto se hace fuera del sistema usando los medios que el arrendador publicó.

```mermaid
sequenceDiagram
    actor V as Visitante
    participant C as PublicacionController
    participant S as PublicacionService
    participant PR as PublicacionRepository
    participant CR as ContactoArrendadorRepository

    V->>C: GET /publicaciones?q=&departamentoId=&municipioId=<br/>&tipoInmuebleId=&precioMin=&precioMax=<br/>&huespedes=&comodidades=&pagina=
    C->>S: buscar(PublicacionFiltroDto, pagina)
    S->>PR: buscarPublicadas(filtro, pagina)
    PR-->>S: Page<Publicacion>
    S-->>C: Page<PublicacionResumenDto>
    C-->>V: 200 OK (resultados)

    V->>C: GET /publicaciones/{id}
    C->>S: obtenerDetalle(id)
    S->>PR: buscarPublicadaPorId(id)
    alt no existe, no está PUBLICADA o fue eliminada
        PR-->>S: vacío
        S-->>C: NoEncontradoException
        C-->>V: 404 No encontrado
    else existe
        PR-->>S: Publicacion (+ inmueble, imágenes, comodidades)
        S->>CR: buscarPorArrendadorId(publicacion.inmueble.arrendadorId)
        CR-->>S: List<ContactoArrendador>
        S-->>C: PublicacionDetalleDto (con contactos del arrendador)
        C-->>V: 200 OK
    end

    Note over V: El visitante contacta al arrendador fuera del sistema<br/>(WhatsApp, teléfono, correo...)
```
