package org.app.spacepassport.controller.api;

import org.app.spacepassport.exception.BusquedaNoValidaException;
import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.service.ImportacionNasaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba solo la capa web: el servicio es simulado y no se llama a la NASA
@WebMvcTest(NasaApiController.class)
class NasaApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImportacionNasaService importacionNasaService;

    @Test
    void buscarDevuelveLosResultadosEnJson() throws Exception {
        when(importacionNasaService.buscar("Kepler-22"))
                .thenReturn(List.of(new ResultadoNasa("Kepler-22 b", "Kepler-22", 2011, null)));

        mockMvc.perform(get("/api/nasa/planetas").param("nombre", "Kepler-22"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Kepler-22 b"))
                .andExpect(jsonPath("$[0].planetaId").doesNotExist());
    }

    @Test
    void unaBusquedaNoValidaDevuelve400ConElMotivo() throws Exception {
        when(importacionNasaService.buscar("ab")).thenThrow(new BusquedaNoValidaException("Escribe entre 3 y 40 caracteres"));

        mockMvc.perform(get("/api/nasa/planetas").param("nombre", "ab"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Escribe entre 3 y 40 caracteres"));
    }

    @Test
    void siLaNasaNoRespondeDevuelve503ConUnMensajeClaro() throws Exception {
        when(importacionNasaService.buscar("Kepler-22"))
                .thenThrow(new ServicioExternoException("No se ha podido consultar la NASA", null));

        mockMvc.perform(get("/api/nasa/planetas").param("nombre", "Kepler-22"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("No se ha podido consultar la NASA"));
    }

    @Test
    void importarDevuelve201ConElPlaneta() throws Exception {
        Planeta kepler22b = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit",
                new Estrella("Kepler-22", 5596.0, 194.64));
        kepler22b.setId(9L);
        when(importacionNasaService.importar("Kepler-22 b")).thenReturn(kepler22b);

        mockMvc.perform(post("/api/nasa/planetas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Kepler-22 b\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.estrella").value("Kepler-22"));
    }
}
