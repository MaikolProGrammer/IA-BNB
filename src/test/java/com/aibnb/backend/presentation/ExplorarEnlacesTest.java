package com.aibnb.backend.presentation;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aibnb.backend.infrastructure.persistence.entity.Publicacion;
import com.aibnb.backend.infrastructure.persistence.repository.PublicacionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ExplorarEnlacesTest {

    @Autowired MockMvc mvc;
    @Autowired PublicacionRepository publicaciones;

    @Test
    void cadaTarjetaDelCatalogoEnlazaAlDetalleYElDetalleResponde() throws Exception {
        String html = mvc.perform(get("/explorar")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        for (Publicacion p : publicaciones.findAll()) {
            String ruta = "/publicaciones/" + p.getId();
            assertTrue(html.contains("href=\"" + ruta + "\""), "falta el enlace a " + ruta);
            mvc.perform(get(ruta)).andExpect(status().isOk());
        }
    }
}
