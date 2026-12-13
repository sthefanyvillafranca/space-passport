package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Sello;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.service.PlanetaService;
import org.app.spacepassport.service.ViajeroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SelloServiceImplTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private SelloRepository selloRepository;

    @Mock
    private ViajeroService viajeroService;

    @Mock
    private PlanetaService planetaService;

    private SelloServiceImpl selloService;

    private final Viajero viajera = new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0);
    private final Planeta trappist1e = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit",
            new Estrella("TRAPPIST-1", 2566.0, 12.42988881));

    @BeforeEach
    void crearServicio() {
        selloService = new SelloServiceImpl(selloRepository, viajeroService, planetaService, RELOJ);
    }

    @Test
    void sellarGuardaElSelloConLaFechaDeHoy() {
        Sello sello;

        when(viajeroService.obtenerPorId(1L)).thenReturn(viajera);
        when(planetaService.obtenerPorId(7L)).thenReturn(trappist1e);
        when(selloRepository.existsByViajeroIdAndPlanetaId(1L, 7L)).thenReturn(false);
        when(selloRepository.saveAndFlush(any(Sello.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        sello = selloService.sellar(1L, 7L);

        assertEquals(LocalDate.of(2026, 12, 5), sello.getFecha());
        assertSame(viajera, sello.getViajero());
        assertSame(trappist1e, sello.getPlaneta());
    }

    @Test
    void sellarDosVecesElMismoPlanetaLanzaExcepcionYNoGuarda() {
        when(viajeroService.obtenerPorId(1L)).thenReturn(viajera);
        when(planetaService.obtenerPorId(7L)).thenReturn(trappist1e);
        when(selloRepository.existsByViajeroIdAndPlanetaId(1L, 7L)).thenReturn(true);

        assertThrows(OperacionNoPermitidaException.class, () -> selloService.sellar(1L, 7L));
        verify(selloRepository, never()).saveAndFlush(any());
    }

    // Otra petición selló el mismo planeta entre la comprobación y el INSERT: salta la restricción única de la tabla
    @Test
    void sellarALaVezQueOtraPeticionLanzaLaMismaExcepcion() {
        OperacionNoPermitidaException excepcion;

        when(viajeroService.obtenerPorId(1L)).thenReturn(viajera);
        when(planetaService.obtenerPorId(7L)).thenReturn(trappist1e);
        when(selloRepository.existsByViajeroIdAndPlanetaId(1L, 7L)).thenReturn(false);
        when(selloRepository.saveAndFlush(any(Sello.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry '1-7' for key 'sello'"));

        excepcion =
                assertThrows(OperacionNoPermitidaException.class, () -> selloService.sellar(1L, 7L));
        assertEquals("TRAPPIST-1 e ya está sellado en este pasaporte", excepcion.getMessage());
    }

    @Test
    void sellarConViajeroInexistenteLanzaExcepcion() {
        when(viajeroService.obtenerPorId(99L)).thenThrow(new RecursoNoEncontradoException("No existe el viajero con id 99"));

        assertThrows(RecursoNoEncontradoException.class, () -> selloService.sellar(99L, 7L));
    }

    @Test
    void eliminarUnSelloDeOtroPasaporteLanzaExcepcionYNoBorra() {
        when(selloRepository.findByIdAndViajeroId(5L, 1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> selloService.eliminar(1L, 5L));
        verify(selloRepository, never()).delete(any());
    }
}
