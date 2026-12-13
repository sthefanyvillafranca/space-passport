package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ViajeroServiceImplTest {

    @Mock
    private ViajeroRepository viajeroRepository;

    @Mock
    private SelloRepository selloRepository;

    @InjectMocks
    private ViajeroServiceImpl viajeroService;

    private final Viajero viajera = new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0);

    @Test
    void obtenerUnViajeroQueNoExisteLanzaExcepcionConElId() {
        RecursoNoEncontradoException excepcion;

        when(viajeroRepository.findById(99L)).thenReturn(Optional.empty());

        excepcion =
                assertThrows(RecursoNoEncontradoException.class, () -> viajeroService.obtenerPorId(99L));
        assertEquals("No existe el viajero con id 99", excepcion.getMessage());
    }

    @Test
    void crearGuardaUnViajeroConSusDatos() {
        Viajero creado;

        when(viajeroRepository.save(any(Viajero.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        creado = viajeroService.crear("Viajera de prueba", LocalDate.of(2004, 3, 14), 58.0);

        assertEquals("Viajera de prueba", creado.getNombre());
        assertEquals(LocalDate.of(2004, 3, 14), creado.getFechaNacimiento());
        assertEquals(58.0, creado.getPeso());
    }

    @Test
    void actualizarCambiaElNombreLaFechaYElPeso() {
        when(viajeroRepository.findById(1L)).thenReturn(Optional.of(viajera));
        when(viajeroRepository.save(viajera)).thenReturn(viajera);

        viajeroService.actualizar(1L, "Viajera editada", LocalDate.of(2005, 6, 30), 62.5);

        assertEquals("Viajera editada", viajera.getNombre());
        assertEquals(LocalDate.of(2005, 6, 30), viajera.getFechaNacimiento());
        assertEquals(62.5, viajera.getPeso());
    }

    // El sello tiene una clave foránea hacia el viajero: si se borrara antes al viajero, MySQL lo rechazaría
    @Test
    void eliminarBorraPrimeroSusSellosYDespuesAlViajero() {
        InOrder orden;

        when(viajeroRepository.findById(1L)).thenReturn(Optional.of(viajera));

        viajeroService.eliminar(1L);

        orden = inOrder(selloRepository, viajeroRepository);
        orden.verify(selloRepository).deleteByViajeroId(1L);
        orden.verify(viajeroRepository).delete(viajera);
    }

    @Test
    void eliminarUnViajeroQueNoExisteNoBorraNada() {
        when(viajeroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> viajeroService.eliminar(99L));
        verify(selloRepository, never()).deleteByViajeroId(anyLong());
        verify(viajeroRepository, never()).delete(any());
    }
}
