package com.aibnb.backend.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Cada filtro de /explorar debe acotar de verdad los resultados (datos sembrados: cabaña y apartamento). */
@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.transaction.annotation.Transactional
class ExplorarFiltrosTest {

    private static final String CABANA = "Cabaña Campestre en la Montaña";
    private static final String APARTAMENTO = "Apartamento Moderno Zona Norte";

    @Autowired MockMvc mvc;
    @Autowired PublicacionRepository publicaciones;

    private Set<String> buscar(String... pares) throws Exception {
        var req = get("/explorar");
        for (int i = 0; i < pares.length; i += 2) req.param(pares[i], pares[i + 1]);
        String html = mvc.perform(req).andReturn().getResponse().getContentAsString();
        return Set.of(CABANA, APARTAMENTO).stream().filter(html::contains).collect(Collectors.toSet());
    }

    private Publicacion de(String titulo) {
        return publicaciones.findAll().stream().filter(p -> p.getTitulo().equals(titulo)).findFirst().orElseThrow();
    }

    @Test void sinFiltrosMuestraTodo() throws Exception {
        assertEquals(Set.of(CABANA, APARTAMENTO), buscar());
    }

    @Test void texto() throws Exception {
        assertEquals(Set.of(CABANA), buscar("q", "cabaña"));
        assertEquals(Set.of(), buscar("q", "zzzzz"));
    }

    @Test void tipoDeInmueble() throws Exception {
        Long tipo = de(APARTAMENTO).getInmueble().getTipoInmueble().getId();
        assertEquals(Set.of(APARTAMENTO), buscar("tipoInmuebleId", String.valueOf(tipo)));
    }

    @Test void huespedesYHabitaciones() throws Exception {
        assertEquals(Set.of(CABANA), buscar("huespedes", "4"));
        assertEquals(Set.of(CABANA), buscar("habitaciones", "2"));
    }

    @Test void precio() throws Exception {
        assertEquals(Set.of(APARTAMENTO), buscar("precioMax", "100000"));
        assertEquals(Set.of(CABANA), buscar("precioMin", "100000"));
    }

    @Test void ubicacion() throws Exception {
        var m = de(APARTAMENTO).getInmueble().getMunicipio();
        assertEquals(Set.of(CABANA, APARTAMENTO), buscar("municipioId", String.valueOf(m.getId())));
        assertEquals(Set.of(), buscar("departamentoId", String.valueOf(m.getDepartamento().getId() + 1000)));
        assertEquals(Set.of(CABANA, APARTAMENTO),
                buscar("departamentoId", String.valueOf(m.getDepartamento().getId())));
    }

    @Test void comodidadesDebenCumplirseTodas() throws Exception {
        var com = de(APARTAMENTO).getInmueble().getComodidades().stream()
                .map(c -> String.valueOf(c.getComodidad().getId())).toList();
        assertEquals(Set.of(APARTAMENTO), buscar("comodidadIds", com.get(0)));
        assertEquals(Set.of(APARTAMENTO), buscar("comodidadIds", com.get(0), "comodidadIds", com.get(1)));
    }

    @Test void filtrosCombinadosSeAcumulan() throws Exception {
        assertEquals(Set.of(), buscar("q", "cabaña", "precioMax", "100000"));
    }
}
