package org.app.spacepassport.controller.api;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.service.EstrellaService;
import org.app.spacepassport.service.PlanetaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EstrellaApiController.class)
class EstrellaApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EstrellaService estrellaService;

    @MockitoBean
    private PlanetaService planetaService;

    @Test
    void listarDevuelveEstrellasComoResumen() throws Exception {
        Estrella estrella = estrella(1L);
        when(estrellaService.obtenerTodas()).thenReturn(List.of(estrella));

        mockMvc.perform(get("/api/estrellas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("TRAPPIST-1"))
                .andExpect(jsonPath("$[0].distancia").value(12.43));
    }

    @Test
    void listarPlanetasDeUnaEstrellaUsaLaConsultaAcotada() throws Exception {
        when(planetaService.obtenerPorEstrella(1L)).thenReturn(List.of(
                new Planeta("TRAPPIST-1 e", 0.92, 0.69, 6.1, 0.646, 2017, "Transit", estrella(1L))));

        mockMvc.perform(get("/api/estrellas/1/planetas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("TRAPPIST-1 e"))
                .andExpect(jsonPath("$[0].estrella").value("TRAPPIST-1"))
                .andExpect(jsonPath("$[0].habitable").value(true));
        verify(planetaService).obtenerPorEstrella(1L);
    }

    @Test
    void listarPlanetasDeUnaEstrellaInexistenteDevuelve404() throws Exception {
        // El controlador solo llama a planetaService: comprobar que la estrella existe es tarea del servicio
        when(planetaService.obtenerPorEstrella(99L))
                .thenThrow(new RecursoNoEncontradoException("No existe la estrella con id 99"));

        mockMvc.perform(get("/api/estrellas/99/planetas"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe la estrella con id 99"));
    }

    private static Estrella estrella(Long id) {
        Estrella estrella = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        estrella.setId(id);
        return estrella;
    }
}
