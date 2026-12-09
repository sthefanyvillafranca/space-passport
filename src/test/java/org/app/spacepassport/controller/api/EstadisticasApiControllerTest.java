package org.app.spacepassport.controller.api;

import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.nasa.EstadisticaDescubrimientos;
import org.app.spacepassport.service.BusquedaNasaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EstadisticasApiController.class)
class EstadisticasApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BusquedaNasaService busquedaNasaService;

    // El gráfico lee anio y total: si el JSON los llamara de otra forma, las barras saldrían sin año
    @Test
    void porAnioDevuelveCuantosPlanetasSeDescubrieronCadaAnio() throws Exception {
        when(busquedaNasaService.estadisticasDescubrimientos()).thenReturn(List.of(
                new EstadisticaDescubrimientos(1992, 2L), new EstadisticaDescubrimientos(2016, 1504L)));

        mockMvc.perform(get("/api/estadisticas/por-anio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].anio").value(1992))
                .andExpect(jsonPath("$[0].total").value(2))
                .andExpect(jsonPath("$[1].anio").value(2016))
                .andExpect(jsonPath("$[1].total").value(1504));
    }

    @Test
    void siLaNasaNoRespondeDevuelve503ConElMotivo() throws Exception {
        when(busquedaNasaService.estadisticasDescubrimientos())
                .thenThrow(new ServicioExternoException("No se ha podido consultar la NASA", null));

        mockMvc.perform(get("/api/estadisticas/por-anio"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("No se ha podido consultar la NASA"));
    }
}
