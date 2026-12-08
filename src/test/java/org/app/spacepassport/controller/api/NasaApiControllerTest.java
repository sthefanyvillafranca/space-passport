package org.app.spacepassport.controller.api;

import org.app.spacepassport.exception.BusquedaNoValidaException;
import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.Descubierto;
import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.nasa.EstadisticaDescubrimientos;
import org.app.spacepassport.service.BusquedaNasaService;
import org.app.spacepassport.service.ImportacionNasaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verifyNoInteractions;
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
    private BusquedaNasaService busquedaNasaService;

    @MockitoBean
    private ImportacionNasaService importacionNasaService;

    @Test
    void buscarDevuelveLosResultadosEnJson() throws Exception {
        when(busquedaNasaService.buscar("Kepler-22"))
                .thenReturn(List.of(new ResultadoNasa("Kepler-22 b", "Kepler-22", 2011, null)));

        mockMvc.perform(get("/api/nasa/planetas").param("nombre", "Kepler-22"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Kepler-22 b"))
                .andExpect(jsonPath("$[0].planetaId").doesNotExist());
    }

    @Test
    void unaBusquedaNoValidaDevuelve400ConElMotivo() throws Exception {
        when(busquedaNasaService.buscar("ab")).thenThrow(new BusquedaNoValidaException("Escribe entre 3 y 40 caracteres"));

        mockMvc.perform(get("/api/nasa/planetas").param("nombre", "ab"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Escribe entre 3 y 40 caracteres"));
    }

    @Test
    void siLaNasaNoRespondeDevuelve503ConUnMensajeClaro() throws Exception {
        when(busquedaNasaService.buscar("Kepler-22"))
                .thenThrow(new ServicioExternoException("No se ha podido consultar la NASA", null));

        mockMvc.perform(get("/api/nasa/planetas").param("nombre", "Kepler-22"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("No se ha podido consultar la NASA"));
    }

    @Test
    void aleatorioDevuelveElPlanetaSorteado() throws Exception {
        when(busquedaNasaService.aleatorio()).thenReturn(new ResultadoNasa("Kepler-16 b", "Kepler-16", 2011, null));

        mockMvc.perform(get("/api/nasa/planetas/aleatorio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Kepler-16 b"));
    }

    @Test
    void descubiertosDevuelveElTotalYLosMasCercanos() throws Exception {
        when(busquedaNasaService.descubiertosEn(1995)).thenReturn(new Descubrimientos(1995, 1,
                List.of(new Descubierto("51 Peg b", "51 Peg", 3L, "Su año dura 4,2 días terrestres", 50.43))));

        mockMvc.perform(get("/api/nasa/planetas/descubiertos/1995"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.anio").value(1995))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.planetas[0].nombre").value("51 Peg b"))
                .andExpect(jsonPath("$.planetas[0].curiosidad").value("Su año dura 4,2 días terrestres"))
                .andExpect(jsonPath("$.planetas[0].distanciaAniosLuz").value(50.43));
    }

    @Test
    void estadisticasDevuelveDescubrimientosAgrupadosPorAnio() throws Exception {
        when(busquedaNasaService.estadisticasDescubrimientos()).thenReturn(List.of(
                new EstadisticaDescubrimientos(1992, 6L), new EstadisticaDescubrimientos(2025, 310L)));

        mockMvc.perform(get("/api/nasa/planetas/estadisticas/descubrimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].anio").value(1992))
                .andExpect(jsonPath("$[0].total").value(6))
                .andExpect(jsonPath("$[1].anio").value(2025))
                .andExpect(jsonPath("$[1].total").value(310));
    }

    @Test
    void unAnioQueNoEsUnNumeroDevuelve400ConElMotivo() throws Exception {
        mockMvc.perform(get("/api/nasa/planetas/descubiertos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El valor 'abc' no es válido para anio"));
        verifyNoInteractions(busquedaNasaService);
    }

    @Test
    void importarDevuelve201ConElPlaneta() throws Exception {
        Planeta kepler22b = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit",
                new Estrella("Kepler-22", 5596.0, 194.64));
        kepler22b.setId(9L);
        kepler22b.setMasaEstimada(false);
        kepler22b.setRadioEstimado(false);
        when(importacionNasaService.importar("Kepler-22 b")).thenReturn(kepler22b);

        mockMvc.perform(post("/api/nasa/planetas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Kepler-22 b\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.estrella").value("Kepler-22"))
                .andExpect(jsonPath("$.masaEstimada").value(false))
                .andExpect(jsonPath("$.radioEstimado").value(false));
    }

    // Planetas importados antes de guardar la procedencia: se envía null y no "false"
    @Test
    void sinProcedenciaLosIndicadoresDeEstimacionSalenNull() throws Exception {
        Planeta kepler22b = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit",
                new Estrella("Kepler-22", 5596.0, 194.64));
        when(importacionNasaService.importar("Kepler-22 b")).thenReturn(kepler22b);

        mockMvc.perform(post("/api/nasa/planetas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Kepler-22 b\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.masaEstimada").value(nullValue()))
                .andExpect(jsonPath("$.radioEstimado").value(nullValue()));
    }
}
