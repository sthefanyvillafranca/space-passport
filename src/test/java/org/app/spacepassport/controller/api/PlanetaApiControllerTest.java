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
import static org.hamcrest.Matchers.nullValue;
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
                .andExpect(jsonPath("$[0].motivoHabitable").value("PODRIA_SERLO"))
                .andExpect(jsonPath("$[1].habitable").value(false))
                .andExpect(jsonPath("$[1].motivoHabitable").value("DEMASIADO_GRANDE"))
                // Sin la energía que recibe no se puede saber: null, igual que en la ficha, y el motivo dice qué falta
                .andExpect(jsonPath("$[2].habitable").value(nullValue()))
                .andExpect(jsonPath("$[2].motivoHabitable").value("SIN_ENERGIA"));
    }

    @Test
    void habitablesDevuelveLosQueEligeElServicio() throws Exception {
        when(planetaService.obtenerHabitables()).thenReturn(List.of(planeta("TRAPPIST-1 e", 0.92, 0.646)));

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
