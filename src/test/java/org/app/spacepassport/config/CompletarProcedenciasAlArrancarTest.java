package org.app.spacepassport.config;

import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.service.ImportacionNasaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompletarProcedenciasAlArrancarTest {

    @Mock
    private ImportacionNasaService importacionNasaService;

    @InjectMocks
    private CompletarProcedenciasAlArrancar alArrancar;

    @Test
    void completaLosPlanetasConLaNasa() {
        when(importacionNasaService.completarProcedencias()).thenReturn(3);

        alArrancar.completar();

        verify(importacionNasaService).completarProcedencias();
    }

    // Si algo falla, la aplicación sigue: solo queda escrito en el registro
    @Test
    void siFallaNoTumbaLaAplicacion() {
        when(importacionNasaService.completarProcedencias())
                .thenThrow(new ServicioExternoException("No se ha podido consultar la NASA", null));

        assertDoesNotThrow(() -> alArrancar.completar());
    }
}
