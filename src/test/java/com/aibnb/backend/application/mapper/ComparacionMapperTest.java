package com.aibnb.backend.application.mapper;

import com.aibnb.backend.application.dto.comparacion.InmuebleComparacionDto;
import com.aibnb.backend.infrastructure.persistence.entity.*;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComparacionMapperTest {

    private final ComparacionMapper mapper = new ComparacionMapper();

    private Publicacion crearPublicacion(BigDecimal precio, BigDecimal area) {
        Departamento departamento = new Departamento();
        departamento.setId(1L);
        departamento.setNombre("Cundinamarca");

        Municipio municipio = new Municipio();
        municipio.setId(1L);
        municipio.setNombre("Bogotá");
        municipio.setDepartamento(departamento);

        TipoInmueble tipo = new TipoInmueble();
        tipo.setId(1L);
        tipo.setNombre("Apartamento");

        Inmueble inmueble = new Inmueble();
        inmueble.setId(1L);
        inmueble.setTipoInmueble(tipo);
        inmueble.setMunicipio(municipio);
        inmueble.setDireccion("Calle 123");
        inmueble.setAreaM2(area);
        inmueble.setHabitaciones(2);
        inmueble.setCamas(3);
        inmueble.setBanos(1);
        inmueble.setMaxHuespedes(4);
        inmueble.setLatitud(new BigDecimal("4.711000"));
        inmueble.setLongitud(new BigDecimal("-74.072100"));

        Publicacion publicacion = new Publicacion();
        publicacion.setId(1L);
        publicacion.setTitulo("Apartamento de prueba");
        publicacion.setPrecioPorNoche(precio);
        publicacion.setMoneda("COP");
        publicacion.setInmueble(inmueble);

        return publicacion;
    }

    private ImagenInmueble crearImagen(String url, boolean portada, int posicion) {
        ImagenInmueble imagen = new ImagenInmueble();
        imagen.setUrl(url);
        imagen.setEsPortada(portada);
        imagen.setPosicion(posicion);
        return imagen;
    }

    private Comodidad crearComodidad(Long id, String nombre) {
        Comodidad comodidad = new Comodidad();
        comodidad.setId(id);
        comodidad.setNombre(nombre);
        comodidad.setCodigo("COM-" + id);
        return comodidad;
    }

    @Test
    void toDto_seleccionaImagenMarcadaComoPortada() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), new BigDecimal("50"));

        ImagenInmueble primera = crearImagen("primera.jpg", false, 1);
        ImagenInmueble portada = crearImagen("portada.jpg", true, 2);

        publicacion.getInmueble().setImagenes(List.of(primera, portada));

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertEquals("portada.jpg", resultado.urlPortada());
    }

    @Test
    void toDto_seleccionaPrimeraImagenCuandoNoHayPortada() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), new BigDecimal("50"));

        publicacion.getInmueble().setImagenes(List.of(
                crearImagen("primera.jpg", false, 1),
                crearImagen("segunda.jpg", false, 2)
        ));

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertEquals("primera.jpg", resultado.urlPortada());
    }

    @Test
    void toDto_devuelveNullCuandoNoHayImagenes() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), new BigDecimal("50"));

        publicacion.getInmueble().setImagenes(List.of());

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertNull(resultado.urlPortada());
    }

    @Test
    void toDto_ordenaComodidadesIgnorandoMayusculas() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), new BigDecimal("50"));

        Inmueble inmueble = publicacion.getInmueble();

        inmueble.setComodidades(List.of(
                new InmuebleComodidad(inmueble, crearComodidad(1L, "wifi")),
                new InmuebleComodidad(inmueble, crearComodidad(2L, "Piscina")),
                new InmuebleComodidad(inmueble, crearComodidad(3L, "aire acondicionado"))
        ));

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertEquals(
                List.of("aire acondicionado", "Piscina", "wifi"),
                resultado.comodidades()
        );
    }

    @Test
    void toDto_calculaPrecioPorMetroCuadrado() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), new BigDecimal("50"));

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertEquals(new BigDecimal("4000.00"), resultado.precioPorM2());
    }

    @Test
    void toDto_redondeaPrecioPorMetroCuadradoConHalfUp() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("100"), new BigDecimal("3"));

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertEquals(new BigDecimal("33.33"), resultado.precioPorM2());
    }

    @Test
    void toDto_noCalculaPrecioCuandoAreaEsNula() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), null);

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertNull(resultado.precioPorM2());
    }

    @Test
    void toDto_noCalculaPrecioCuandoAreaEsCero() {
        Publicacion publicacion = crearPublicacion(
                new BigDecimal("200000"), BigDecimal.ZERO);

        InmuebleComparacionDto resultado = mapper.toDto(publicacion);

        assertNull(resultado.precioPorM2());
    }
}