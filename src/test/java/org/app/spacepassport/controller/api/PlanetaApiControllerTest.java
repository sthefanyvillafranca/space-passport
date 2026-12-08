package org.app.spacepassport.controller.api;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.service.PlanetaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

@WebMvcTest(PlanetaApiController.class)
class PlanetaApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlanetaService planetaService;

    @Test
    void listarDevuelveCatalogoYMarcaHabitabilidad() throws Exception {
        when(planetaService.obtenerTodos()).thenReturn(List.of(
                planeta("TRAPPIST-1 e", 0.92, 0.646),
                planeta("Kepler-22 b", 2.4, 1.0),
                planeta("Planeta sin energía", 0.9, null)));

        mockMvc.perform(get("/api/planetas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(3)))
                .andExpect(jsonPath("$[0].habitable").value(true))
                .andExpect(jsonPath("$[1].habitable").value(false))
                .andExpect(jsonPath("$[2].habitable").value(false));
    }

    @Test
    void habitablesSoloDevuelveRocososEnLaZona() throws Exception {
        when(planetaService.obtenerTodos()).thenReturn(List.of(
                planeta("TRAPPIST-1 e", 0.92, 0.646),
                planeta("Kepler-22 b", 2.4, 1.0),
                planeta("Rocoso fuera de zona", 1.0, 2.0)));

        mockMvc.perform(get("/api/planetas/habitables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("TRAPPIST-1 e"))
                .andExpect(jsonPath("$[0].habitable").value(true));
    }

    private static Planeta planeta(String nombre, double radio, Double energia) {
        return new Planeta(nombre, radio, 1.0, 10.0, energia, 2020, "Transit",
                new Estrella("Estrella de " + nombre, 5000.0, 10.0));
    }
}
