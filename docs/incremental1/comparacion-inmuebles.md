# Motor de comparación de inmuebles — primera iteración

## Alcance
La ruta `GET /comparar` permite seleccionar de 2 a 4 publicaciones en estado `PUBLICADA` y presenta una matriz comparativa. La implementación reutiliza las entidades y el repositorio existentes; no introduce servicios externos.

## Componentes
- `ComparacionController`: expone la pantalla de selección y comparación.
- `ComparacionService` / `ComparacionServiceImpl`: valida la selección, recupera las publicaciones y construye los datos comparables.
- `InmuebleComparacionDto`: transporta los datos listos para la vista.
- `templates/comparacion/index.html`: selección y tabla comparativa.
- `PublicacionRepository`: consulta publicaciones existentes.

## Criterios
Se comparan tipo, municipio/departamento, dirección, precio por noche, área, precio por m² por noche, habitaciones, camas, baños, capacidad, comodidades y coordenadas. Si el área no está registrada o es cero, el precio por m² se muestra como no disponible. Las comodidades se ordenan alfabéticamente para facilitar la lectura.

## Uso
1. Ejecutar la aplicación con `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
2. Abrir `http://localhost:8080/comparar`.
3. Seleccionar entre 2 y 4 publicaciones disponibles. En un selector múltiple, usar Ctrl (Windows/Linux) o Command (macOS) para marcar varias.
4. Pulsar **Comparar seleccionados**.

## Limitaciones conocidas de esta iteración
- El precio comparado es por noche porque el modelo actual almacena `precio_por_noche`; no se interpreta como canon mensual.
- El indicador por m² divide el precio por noche entre el área, por lo que su unidad es moneda/m²/noche.
- Las coordenadas se muestran, pero aún no se calcula distancia geográfica ni proximidad a puntos de interés.
- No se genera un ganador ni un puntaje de conveniencia; esta versión es descriptiva.
- Solo se admiten publicaciones públicas en estado `PUBLICADA`.
