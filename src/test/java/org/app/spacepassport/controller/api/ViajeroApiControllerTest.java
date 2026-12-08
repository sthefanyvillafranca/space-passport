package org.app.spacepassport.controller.api;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.service.ViajeroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba solo la capa web: el servicio es simulado y no hay base de datos
@WebMvcTest(ViajeroApiController.class)
class ViajeroApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ViajeroService viajeroService;

    @Test
    void crearDevuelve201ConLaUbicacionYElViajero() throws Exception {
        when(viajeroService.crear("Ada", LocalDate.of(2000, 1, 1), 60.0)).thenReturn(viajeroConId(7L));

        mockMvc.perform(post("/api/viajeros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Ada\", \"fechaNacimiento\": \"2000-01-01\", \"peso\": 60}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/viajeros/7")))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nombre").value("Ada"))
                .andExpect(jsonPath("$.fechaNacimiento").value("2000-01-01"))
                .andExpect(jsonPath("$.peso").value(60.0));
    }

    @Test
    void crearSinNombreDevuelve400ConElMotivoYNoCrea() throws Exception {
        mockMvc.perform(post("/api/viajeros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fechaNacimiento\": \"2000-01-01\", \"peso\": 60}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El nombre es obligatorio"));
        verify(viajeroService, never()).crear(anyString(), any(), anyDouble());
    }

    @Test
    void crearConFechaDeNacimientoFuturaDevuelve400() throws Exception {
        mockMvc.perform(post("/api/viajeros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Ada\", \"fechaNacimiento\": \"2999-01-01\", \"peso\": 60}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La fecha de nacimiento tiene que ser anterior a hoy"));
    }

    // La cabecera Location de crear apunta aquí
    @Test
    void obtenerDevuelveElViajeroEnJson() throws Exception {
        when(viajeroService.obtenerPorId(7L)).thenReturn(viajeroConId(7L));

        mockMvc.perform(get("/api/viajeros/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ada"))
                .andExpect(jsonPath("$.peso").value(60.0));
    }

    @Test
    void obtenerUnViajeroQueNoExisteDevuelve404ConElMotivo() throws Exception {
        when(viajeroService.obtenerPorId(99L)).thenThrow(new RecursoNoEncontradoException("No existe el viajero con id 99"));

        mockMvc.perform(get("/api/viajeros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe el viajero con id 99"));
    }

    private static Viajero viajeroConId(Long id) {
        Viajero viajero = new Viajero("Ada", LocalDate.of(2000, 1, 1), 60.0);
        viajero.setId(id);
        return viajero;
    }
}
