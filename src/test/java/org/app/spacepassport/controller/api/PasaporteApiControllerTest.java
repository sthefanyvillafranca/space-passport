package org.app.spacepassport.controller.api;

import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.ficha.Ficha;
import org.app.spacepassport.ficha.TipoPlaneta;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.PlanetaResumen;
import org.app.spacepassport.pasaporte.SelloPasaporte;
import org.app.spacepassport.ruta.Ruta;
import org.app.spacepassport.ruta.TramoRuta;
import org.app.spacepassport.service.PasaporteService;
import org.app.spacepassport.service.SelloService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba solo la capa web: los servicios son simulados y no hay base de datos
@WebMvcTest(PasaporteApiController.class)
class PasaporteApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PasaporteService pasaporteService;

    @MockitoBean
    private SelloService selloService;

    private final Pasaporte pasaporte = new Pasaporte(1L, "Viajera de ejemplo", 20, 60.0, List.of(
            new SelloPasaporte(5L, LocalDate.of(2026, 12, 5),
                    new PlanetaResumen(7L, "TRAPPIST-1 e", "TRAPPIST-1", 0.92, 6.101013, 0.646, 12.43, 2017, "Transit"),
                    new Ficha("TRAPPIST-1 e", "TRAPPIST-1", TipoPlaneta.ROCOSO, true,
                            1197.34, 0.8176, 49.05, 40.54, 714_931.0))));

    @Test
    void devuelveElPasaporteEnJson() throws Exception {
        when(pasaporteService.obtener(1L)).thenReturn(pasaporte);

        mockMvc.perform(get("/api/viajeros/1/pasaporte"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viajero").value("Viajera de ejemplo"))
                .andExpect(jsonPath("$.sellos[0].fecha").value("2026-12-05"))
                .andExpect(jsonPath("$.sellos[0].planeta.nombre").value("TRAPPIST-1 e"))
                .andExpect(jsonPath("$.sellos[0].ficha.tipo").value("Rocoso"))
                .andExpect(jsonPath("$.sellos[0].ficha.pesoEnElPlaneta").value(49.05));
    }

    @Test
    void devuelveLaRutaEnJson() throws Exception {
        when(pasaporteService.obtenerRuta(1L)).thenReturn(new Ruta(List.of(
                new TramoRuta("Tierra", "Sistema solar", "TRAPPIST-1 e", "TRAPPIST-1", 40.54, 714_931.0, false)),
                0, 40.54, 714_931.0, 40.54));

        mockMvc.perform(get("/api/viajeros/1/ruta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tramos[0].origen").value("Tierra"))
                .andExpect(jsonPath("$.tramos[0].distanciaAniosLuz").value(40.54))
                .andExpect(jsonPath("$.escalas").value(0));
    }

    @Test
    void viajeroInexistenteDevuelve404ConElMotivo() throws Exception {
        when(pasaporteService.obtener(99L)).thenThrow(new RecursoNoEncontradoException("No existe el viajero con id 99"));

        mockMvc.perform(get("/api/viajeros/99/pasaporte"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe el viajero con id 99"));
    }

    @Test
    void sellarDevuelve201YElPasaporteActualizado() throws Exception {
        when(pasaporteService.obtener(1L)).thenReturn(pasaporte);

        mockMvc.perform(post("/api/viajeros/1/sellos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"planetaId\": 7}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sellos[0].planeta.nombre").value("TRAPPIST-1 e"));
        verify(selloService).sellar(1L, 7L);
    }

    @Test
    void sellarSinPlanetaDevuelve400YNoSella() throws Exception {
        mockMvc.perform(post("/api/viajeros/1/sellos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Elige un planeta"));
        verify(selloService, never()).sellar(any(), any());
    }

    @Test
    void sellarUnPlanetaYaSelladoDevuelve409() throws Exception {
        when(selloService.sellar(1L, 7L))
                .thenThrow(new OperacionNoPermitidaException("TRAPPIST-1 e ya está sellado en este pasaporte"));

        mockMvc.perform(post("/api/viajeros/1/sellos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"planetaId\": 7}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("TRAPPIST-1 e ya está sellado en este pasaporte"));
    }

    @Test
    void quitarUnSelloDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/viajeros/1/sellos/5"))
                .andExpect(status().isNoContent());
        verify(selloService).eliminar(1L, 5L);
    }
}
