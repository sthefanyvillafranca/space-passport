package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.service.EstrellaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanetaServiceImplTest {

    @Mock
    private PlanetaRepository planetaRepository;

    @Mock
    private EstrellaService estrellaService;

    @InjectMocks
    private PlanetaServiceImpl planetaService;

    @Test
    void crearAsignaLaEstrellaElegida() {
        Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        Planeta planeta = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.10, 0.646, 2017, "Transit", null);
        when(planetaRepository.existsByNombreIgnoreCase("TRAPPIST-1 e")).thenReturn(false);
        when(estrellaService.obtenerPorId(1L)).thenReturn(trappist1);
        when(planetaRepository.save(planeta)).thenReturn(planeta);

        Planeta guardado = planetaService.crear(planeta, 1L);

        assertSame(trappist1, guardado.getEstrella());
    }

    @Test
    void crearConNombreRepetidoLanzaExcepcionYNoGuarda() {
        Planeta planeta = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.10, 0.646, 2017, "Transit", null);
        when(planetaRepository.existsByNombreIgnoreCase("TRAPPIST-1 e")).thenReturn(true);

        assertThrows(NombreDuplicadoException.class, () -> planetaService.crear(planeta, 1L));
        verify(planetaRepository, never()).save(any());
    }
}
