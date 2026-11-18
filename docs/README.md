# docs

Documentación de diseño del proyecto, toda en español (incluidos los identificadores de base de datos y de código). Diagramas en Mermaid; GitHub y la mayoría de IDEs los renderizan.

Se versiona por incrementos: cada carpeta contiene el diseño tal como quedó al cerrar ese incremento.

| Incremento | Alcance |
|---|---|
| [incremental1](incremental1/) | Modelo de datos, casos de uso y secuencias de: inicio de sesión, CRUD de inmuebles del arrendador y exploración/contacto del visitante |
| **Checkpoint 2** | Implementación de Servicios de Aplicación (`InmuebleService`, `PublicacionService`), Mappers manuales y Suite de Pruebas de Integración con H2 |

## incremental1

| Documento | Contenido |
|---|---|
| [modelo-de-datos.md](incremental1/modelo-de-datos.md) | Diagrama entidad-relación y decisiones de modelado |
| [casos-de-uso.md](incremental1/casos-de-uso.md) | Diagrama de casos de uso y especificación resumida |
| [diagramas-de-secuencia.md](incremental1/diagramas-de-secuencia.md) | Secuencias: inicio de sesión, CRUD de inmuebles, exploración/contacto del visitante |

## Autenticación

Spring Security con formulario de login y sesión HTTP (`SecurityConfig`). Las contraseñas se guardan con BCrypt. El catálogo y el detalle de publicaciones son públicos; `/arrendador/**` e `/inmuebles/**` exigen el rol `ARRENDADOR`, y cada operación valida además que el inmueble pertenezca a la cuenta autenticada.
