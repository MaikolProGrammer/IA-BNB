# Modelo de datos

Diagrama entidad-relación (Mermaid). Todo el modelo está en español (tablas, columnas y valores), en `snake_case` y sin tildes ni eñes. Modelo normalizado (3FN).

## Convenciones

- Toda PK es `bigint` autoincremental (`id`).
- `creado_en` / `actualizado_en` en todas las tablas transaccionales. Las tablas maestras (`departamento`, `municipio`, `rol`, `tipo_documento`, `tipo_inmueble`, `tipo_contacto`, `comodidad`) **no** los llevan: son datos estáticos cargados por seeder.
- Borrado lógico con `eliminado_en` en `inmueble` y `publicacion`.
- Los estados con pocos valores cerrados se modelan como enum (`estado`); los catálogos que pueden crecer, como tablas maestras.

## Diagrama ER

```mermaid
erDiagram
    %% ===== Identidad =====
    ROL ||--o{ CUENTA_USUARIO : "se asigna a"
    CUENTA_USUARIO ||--o| ARRENDADOR : "tiene perfil"
    TIPO_DOCUMENTO ||--o{ ARRENDADOR : "se identifica con"

    %% ===== Arrendador =====
    ARRENDADOR ||--o{ CONTACTO_ARRENDADOR : "publica"
    TIPO_CONTACTO ||--o{ CONTACTO_ARRENDADOR : "clasifica"
    ARRENDADOR ||--o{ INMUEBLE : "es dueño de"

    %% ===== Territorial (maestras) =====
    DEPARTAMENTO ||--o{ MUNICIPIO : "contiene"
    MUNICIPIO ||--o{ INMUEBLE : "ubicado en"

    %% ===== Inmueble =====
    TIPO_INMUEBLE ||--o{ INMUEBLE : "clasifica"
    INMUEBLE ||--o{ IMAGEN_INMUEBLE : "tiene"
    INMUEBLE ||--o{ INMUEBLE_COMODIDAD : "ofrece"
    COMODIDAD ||--o{ INMUEBLE_COMODIDAD : "incluida en"

    %% ===== Publicaciones =====
    INMUEBLE ||--o{ PUBLICACION : "se anuncia en"

    ROL {
        bigint id PK
        varchar nombre UK "ARRENDADOR, ..."
        varchar descripcion
    }

    CUENTA_USUARIO {
        bigint id PK
        bigint rol_id FK
        varchar correo UK
        varchar hash_contrasena
        enum estado "ACTIVA, INACTIVA, BLOQUEADA"
        timestamp ultimo_acceso_en
        timestamp creado_en
        timestamp actualizado_en
    }

    TIPO_DOCUMENTO {
        bigint id PK
        varchar codigo UK "CC, CE, NIT, PASAPORTE"
        varchar nombre
    }

    ARRENDADOR {
        bigint id PK
        bigint cuenta_usuario_id FK, UK
        bigint tipo_documento_id FK
        varchar numero_documento
        varchar nombres
        varchar apellidos
        varchar url_foto_perfil
        text biografia
        timestamp creado_en
        timestamp actualizado_en
    }

    TIPO_CONTACTO {
        bigint id PK
        varchar codigo UK "TELEFONO, WHATSAPP, CORREO, INSTAGRAM, ..."
        varchar nombre
    }

    CONTACTO_ARRENDADOR {
        bigint id PK
        bigint arrendador_id FK
        bigint tipo_contacto_id FK
        varchar valor
        boolean es_principal
        timestamp creado_en
        timestamp actualizado_en
    }

    DEPARTAMENTO {
        bigint id PK
        varchar codigo_dane UK
        varchar nombre
    }

    MUNICIPIO {
        bigint id PK
        bigint departamento_id FK
        varchar codigo_dane UK
        varchar nombre
    }

    TIPO_INMUEBLE {
        bigint id PK
        varchar codigo UK "CASA, APARTAMENTO, FINCA, HABITACION, ..."
        varchar nombre
    }

    INMUEBLE {
        bigint id PK
        bigint arrendador_id FK
        bigint tipo_inmueble_id FK
        bigint municipio_id FK
        varchar direccion
        decimal latitud
        decimal longitud
        int max_huespedes
        int habitaciones
        int camas
        int banos
        decimal area_m2
        timestamp creado_en
        timestamp actualizado_en
        timestamp eliminado_en
    }

    IMAGEN_INMUEBLE {
        bigint id PK
        bigint inmueble_id FK
        varchar url
        int posicion
        boolean es_portada
        timestamp creado_en
        timestamp actualizado_en
    }

    COMODIDAD {
        bigint id PK
        varchar codigo UK "WIFI, PISCINA, PARQUEADERO, ..."
        varchar nombre
    }

    INMUEBLE_COMODIDAD {
        bigint inmueble_id PK, FK
        bigint comodidad_id PK, FK
        timestamp creado_en
    }

    PUBLICACION {
        bigint id PK
        bigint inmueble_id FK
        varchar titulo
        text descripcion
        decimal precio_por_noche
        char moneda "COP"
        enum estado "BORRADOR, PUBLICADA, PAUSADA"
        timestamp publicada_en
        timestamp creado_en
        timestamp actualizado_en
        timestamp eliminado_en
    }

```

## Decisiones de diseño

| Decisión | Razón |
|---|---|
| `cuenta_usuario` separada de `arrendador` | La cuenta solo gestiona autenticación (correo, hash, rol, estado). `arrendador` guarda los datos propios. Relación 1:0..1 (`arrendador.cuenta_usuario_id` UNIQUE) permite que a futuro existan otros tipos de usuario (por ejemplo, huésped) con su propia tabla de perfil. |
| `publicacion` separada de `inmueble` | `inmueble` describe el bien físico (ubicación, capacidad). `publicacion` es el anuncio comercial (título, precio, estado). Un inmueble puede tener varias publicaciones en el tiempo sin duplicar sus datos físicos. |
| `departamento` → `municipio` | Organización territorial de Colombia con códigos DANE. `inmueble` solo referencia `municipio_id`; el departamento se deriva. Tablas maestras sin timestamps. |
| `contacto_arrendador` + `tipo_contacto` | Un arrendador puede tener N medios de contacto de tipos distintos; nuevos tipos no requieren cambios de esquema. |
| `inmueble_comodidad` | Tabla puente N:M con PK compuesta. |
| Moneda en `publicacion` | Todos los precios son en `COP` en el MVP; el campo `moneda` se deja por si se amplía. |
| Sin tabla de visitantes | Los visitantes no se autentican ni se persisten (ver [casos de uso](casos-de-uso.md)). |
