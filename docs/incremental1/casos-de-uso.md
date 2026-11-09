# Casos de uso

Mermaid no tiene diagrama UML de casos de uso nativo; se representa con `flowchart` (actores como nodos, casos de uso como óvalos, frontera del sistema como `subgraph`). Las relaciones `include` / `extend` van como flechas punteadas.

## Actores

| Actor | Descripción |
|---|---|
| Visitante | Persona sin cuenta que explora publicaciones y contacta arrendadores. |
| Arrendador | Usuario autenticado que gestiona sus inmuebles y publicaciones. |
| Sistema de autenticación | Componente que valida credenciales y emite/valida el token. |

## Diagrama

```mermaid
flowchart LR
    Visitante(["👤 Visitante"])
    Arrendador(["👤 Arrendador"])
    Auth(["⚙️ Sistema de autenticación"])

    subgraph SYS["Sistema IA-BNB"]
        direction TB

        subgraph AUTH["Autenticación"]
            UC1(["Iniciar sesión"])
            UC2(["Validar credenciales"])
            UC3(["Cerrar sesión"])
        end

        subgraph MGMT["Gestión de inmuebles (CRUD)"]
            UC4(["Crear inmueble"])
            UC5(["Listar mis inmuebles"])
            UC6(["Ver detalle del inmueble"])
            UC7(["Actualizar inmueble"])
            UC8(["Eliminar inmueble"])
            UC9(["Gestionar imágenes"])
            UC10(["Gestionar comodidades"])
            UC11(["Gestionar publicación"])
            UC12(["Gestionar contactos"])
        end

        subgraph EXPLORE["Exploración y contacto"]
            UC13(["Explorar publicaciones"])
            UC14(["Buscar por texto"])
            UC15(["Filtrar publicaciones"])
            UC16(["Ver detalle de la publicación"])
            UC17(["Ver contactos del arrendador"])
        end
    end

    Arrendador --- UC1
    Arrendador --- UC3
    UC1 -. include .-> UC2
    UC2 --- Auth

    Arrendador --- UC4
    Arrendador --- UC5
    Arrendador --- UC6
    Arrendador --- UC7
    Arrendador --- UC8
    Arrendador --- UC12

    UC4 -. include .-> UC1
    UC5 -. include .-> UC1
    UC7 -. include .-> UC1
    UC8 -. include .-> UC1
    UC12 -. include .-> UC1

    UC9 -. extend .-> UC4
    UC9 -. extend .-> UC7
    UC10 -. extend .-> UC4
    UC10 -. extend .-> UC7
    UC11 -. extend .-> UC4
    UC11 -. extend .-> UC7

    Visitante --- UC13
    Visitante --- UC16
    Visitante --- UC17
    UC14 -. extend .-> UC13
    UC15 -. extend .-> UC13
    UC13 -. include .-> UC16
    UC17 -. extend .-> UC16
```

## Especificación resumida

### Autenticación

| ID | Caso de uso | Actor | Precondición | Resultado |
|---|---|---|---|---|
| UC1 | Iniciar sesión | Arrendador | Cuenta existente y `ACTIVA` | Token de sesión; se actualiza `ultimo_acceso_en` |
| UC2 | Validar credenciales | Sistema de autenticación | — | Credenciales válidas o inválidas |
| UC3 | Cerrar sesión | Arrendador | Sesión activa | Sesión invalidada |

### Gestión de inmuebles

Todos requieren sesión (incluyen UC1) y operan **solo sobre inmuebles del arrendador autenticado**.

| ID | Caso de uso | Notas |
|---|---|---|
| UC4 | Crear inmueble | Datos físicos y municipio; opcionalmente imágenes, comodidades y publicación |
| UC5 | Listar mis inmuebles | Paginado |
| UC6 | Ver detalle del inmueble | Incluye imágenes, comodidades y publicaciones |
| UC7 | Actualizar inmueble | Solo el dueño |
| UC8 | Eliminar inmueble | Borrado lógico (`eliminado_en`); sus publicaciones dejan de ser visibles |
| UC9 | Gestionar imágenes | Subir, reordenar, marcar portada, eliminar |
| UC10 | Gestionar comodidades | Asignar o quitar comodidades |
| UC11 | Gestionar publicación | Título, descripción, precio, estado (`BORRADOR/PUBLICADA/PAUSADA`) |
| UC12 | Gestionar contactos | CRUD de los medios de contacto del arrendador |

### Exploración y contacto

No requieren autenticación. Solo se muestran publicaciones `PUBLICADA` y no eliminadas.

| ID | Caso de uso | Notas |
|---|---|---|
| UC13 | Explorar publicaciones | Listado paginado |
| UC14 | Buscar por texto | Sobre título y descripción |
| UC15 | Filtrar publicaciones | Departamento, municipio, tipo de inmueble, rango de precio, huéspedes, habitaciones, comodidades |
| UC16 | Ver detalle de la publicación | Fotos, descripción, ubicación, comodidades |
| UC17 | Ver contactos del arrendador | El visitante contacta al arrendador fuera del sistema (WhatsApp, teléfono, etc.) |
