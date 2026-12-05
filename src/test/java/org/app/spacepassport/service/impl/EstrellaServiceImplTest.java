package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstrellaServiceImplTest {

    @Mock
    private EstrellaRepository estrellaRepository;

    @Mock
    private PlanetaRepository planetaRepository;

    @InjectMocks
    private EstrellaServiceImpl estrellaService;

    @Test
    void crearConNombreRepetidoLanzaExcepcionYNoGuarda() {
        Estrella estrella = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        when(estrellaRepository.existsByNombreIgnoreCase("TRAPPIST-1")).thenReturn(true);

        assertThrows(NombreDuplicadoException.class, () -> estrellaService.crear(estrella));
        verify(estrellaRepository, never()).save(any());
    }

    @Test
    void eliminarEstrellaConPlanetasLanzaExcepcionYNoBorra() {
        Estrella estrella = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        when(estrellaRepository.findById(1L)).thenReturn(Optional.of(estrella));
        when(planetaRepository.existsByEstrellaId(1L)).thenReturn(true);

        assertThrows(OperacionNoPermitidaException.class, () -> estrellaService.eliminar(1L));
        verify(estrellaRepository, never()).delete(any());
    }

    @Test
    void eliminarEstrellaSinPlanetasLaBorra() {
        Estrella estrella = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        when(estrellaRepository.findById(1L)).thenReturn(Optional.of(estrella));
        when(planetaRepository.existsByEstrellaId(1L)).thenReturn(false);

        estrellaService.eliminar(1L);

        verify(estrellaRepository).delete(estrella);
    }

    @Test
    void obtenerPorIdInexistenteLanzaExcepcion() {
        when(estrellaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> estrellaService.obtenerPorId(99L));
    }
}
