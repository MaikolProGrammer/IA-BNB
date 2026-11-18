# IA-BNB
IA-BNB es una plataforma de alquiler de inmuebles que permite a los usuarios gestionar sus propiedades, publicarlas para alquiler público y comparar los anuncios disponibles para tomar decisiones informadas.

*(English: IA-BNB is a property rental platform that enables users to manage their properties, list them for public rental, and compare available listings to make informed decisions.)*

## Requisitos previos

- **JDK 21** (el `pom.xml` exige `java.version=21`; debe ser un JDK completo, no solo un JRE).
- Conexión a internet la primera vez: el wrapper `mvnw` descarga Maven 3.10.0 y las dependencias.
- No hace falta instalar Maven ni una base de datos: se usa H2 en memoria.

Verifica tu versión de Java:

```bash
java -version    # debe indicar 21
```

Si tienes varias versiones instaladas (por ejemplo, 17 y 21), apunta la variable `JAVA_HOME` de tu terminal a la instalación del JDK 21 (con el gestor de JDK que uses, como SDKMAN o el selector de tu sistema operativo) antes de ejecutar los comandos.

## Levantar el proyecto

```bash
git clone https://github.com/MaikolProGrammer/IA-BNB.git
cd IA-BNB
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

La aplicación queda disponible en <http://localhost:8080> cuando aparece en consola `Started BackendApplication`.

| Ruta | Descripción |
|---|---|
| <http://localhost:8080/explorar> | Exploración de publicaciones |
| <http://localhost:8080/login> | Inicio de sesión |
| <http://localhost:8080/register> | Registro de arrendador |
| <http://localhost:8080/h2-console> | Consola de la base de datos H2 |

Para entrar a la consola H2 usa: JDBC URL `jdbc:h2:mem:aibnbdb`, usuario `sa`, contraseña vacía.

La base de datos es **en memoria**: los datos se pierden al detener la aplicación y se vuelven a cargar (departamentos y municipios desde `src/main/resources/seed/`) en cada arranque.

### Cambiar el puerto

Si el puerto 8080 está ocupado (`java.net.BindException: La dirección ya se está usando`):

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

## Usuarios de prueba

Al iniciar, la base de datos (H2 en memoria) se llena automáticamente con datos de prueba (`DatabaseSeeder`). Puedes iniciar sesión en <http://localhost:8080/login> con:

| Correo | Contraseña | Rol | Inmueble publicado |
|---|---|---|---|
| `admin@system.com` | `Admin2026` | ARRENDADOR | Apartamento Moderno Zona Norte |
| `user@system.com` | `User2026` | ARRENDADOR | Cabaña Campestre en la Montaña |
| `giancacola@gmail.com` | `Contraseña123` | ARRENDADOR | Rooftop Penthouse Exclusivo en Ricaurte, Cabaña con Chimenea en la Laguna de Tota y Cabaña en Vereda La Valvanera, Garagoa |

> Los datos viven en memoria: se recrean en cada arranque y se pierden al detener la aplicación. El MVP solo tiene el rol `ARRENDADOR`.

### Generar un JAR ejecutable (opcional)

```bash
./mvnw clean package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

## Ejecutar las pruebas

```bash
./mvnw test
```

## Documentación

El diseño del proyecto (modelo de datos, casos de uso, secuencias) está en [`docs/`](docs/README.md).
