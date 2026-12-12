package org.app.spacepassport.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(GlosarioController.class)
class GlosarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void laPaginaEnsenaLosTerminosConSuAnclaYSuFuente() throws Exception {
        mockMvc.perform(get("/glosario"))
                .andExpect(status().isOk())
                .andExpect(view().name("glosario"))
                .andExpect(content().string(containsString("id=\"zona-habitable\"")))
                .andExpect(content().string(containsString("Demasiada energía")))
                .andExpect(content().string(containsString("Fuente: Kopparapu et al. (2014)")));
    }

    @Test
    void elMenuEnlazaAlGlosario() throws Exception {
        mockMvc.perform(get("/glosario"))
                .andExpect(content().string(containsString("href=\"/glosario\"")));
    }
}
