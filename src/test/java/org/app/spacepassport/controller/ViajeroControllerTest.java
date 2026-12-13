package org.app.spacepassport.controller;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.service.ViajeroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// Prueba las páginas de viajeros con el servicio simulado: no hay base de datos
@WebMvcTest(ViajeroController.class)
class ViajeroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ViajeroService viajeroService;

    @Test
    void laListaMuestraLosViajeros() throws Exception {
        when(viajeroService.obtenerTodos()).thenReturn(List.of(viajeroConId(1L)));

        mockMvc.perform(get("/viajeros"))
                .andExpect(status().isOk())
                .andExpect(view().name("viajeros/lista"))
                .andExpect(model().attributeExists("viajeros"));
    }

    @Test
    void crearConDatosValidosVuelveALaListaConUnAviso() throws Exception {
        when(viajeroService.crear("Ada", LocalDate.of(2000, 1, 1), 60.0)).thenReturn(viajeroConId(7L));

        mockMvc.perform(post("/viajeros")
                        .param("nombre", "Ada")
                        .param("fechaNacimiento", "2000-01-01")
                        .param("peso", "60"))
                .andExpect(redirectedUrl("/viajeros"))
                .andExpect(flash().attribute("mensaje", "Viajero creado: Ada"));
    }

    // StringTrimmerEditor convierte "   " en null, así que @NotBlank salta
    @Test
    void crearSinNombreVuelveAlFormularioConElErrorYNoCrea() throws Exception {
        mockMvc.perform(post("/viajeros")
                        .param("nombre", "   ")
                        .param("fechaNacimiento", "2000-01-01")
                        .param("peso", "60"))
                .andExpect(status().isOk())
                .andExpect(view().name("viajeros/formulario"))
                .andExpect(model().attributeHasFieldErrors("viajero", "nombre"))
                .andExpect(content().string(containsString("aria-current=\"page\"")))
                .andExpect(content().string(containsString(">Nuevo viajero</span>")));
        verify(viajeroService, never()).crear(anyString(), any(), anyDouble());
    }

    @Test
    void editarRellenaElFormularioConLosDatosDelViajero() throws Exception {
        when(viajeroService.obtenerPorId(7L)).thenReturn(viajeroConId(7L));

        mockMvc.perform(get("/viajeros/7/editar"))
                .andExpect(status().isOk())
                .andExpect(view().name("viajeros/formulario"))
                .andExpect(model().attribute("accion", "/viajeros/7"))
                .andExpect(content().string(containsString(">Editar Ada</span>")));
    }

    @Test
    void editarConErroresConservaElNombreGuardadoEnLasMigas() throws Exception {
        when(viajeroService.obtenerPorId(7L)).thenReturn(viajeroConId(7L));

        mockMvc.perform(post("/space/viajeros/7").contextPath("/space")
                        .param("nombre", "Otro nombre")
                        .param("peso", "60"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("viajero", "fechaNacimiento"))
                .andExpect(content().string(containsString("<a href=\"/space/\">Inicio</a>")))
                .andExpect(content().string(containsString("<a href=\"/space/viajeros\">Viajeros</a>")))
                .andExpect(content().string(containsString(">Editar Ada</span>")));
    }

    @Test
    void editarUnViajeroQueNoExisteDevuelve404() throws Exception {
        when(viajeroService.obtenerPorId(99L)).thenThrow(new RecursoNoEncontradoException("No existe el viajero con id 99"));

        mockMvc.perform(get("/viajeros/99/editar"))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarBorraElViajeroYVuelveALaLista() throws Exception {
        mockMvc.perform(post("/viajeros/7/eliminar"))
                .andExpect(redirectedUrl("/viajeros"))
                .andExpect(flash().attribute("mensaje", "Viajero eliminado junto con todos sus sellos"));
        verify(viajeroService).eliminar(7L);
    }

    private static Viajero viajeroConId(Long id) {
        Viajero viajero = new Viajero("Ada", LocalDate.of(2000, 1, 1), 60.0);
        viajero.setId(id);
        return viajero;
    }
}
