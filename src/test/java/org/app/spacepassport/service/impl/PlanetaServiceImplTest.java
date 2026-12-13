package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.service.EstrellaService;
import org.app.spacepassport.sistemasolar.PlanetaSolar;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @Mock
    private SelloRepository selloRepository;

    @InjectMocks
    private PlanetaServiceImpl planetaService;

    @Test
    void obtenerPorEstrellaInexistenteLanzaExcepcionYNoBuscaPlanetas() {
        when(estrellaService.obtenerPorId(99L)).thenThrow(new RecursoNoEncontradoException("No existe la estrella con id 99"));

        assertThrows(RecursoNoEncontradoException.class, () -> planetaService.obtenerPorEstrella(99L));
        verify(planetaRepository, never()).findAllByEstrellaIdOrderByNombreAsc(any());
    }

    @Test
    void obtenerHabitablesSoloDevuelveLosRocososEnLaZona() {
        Estrella estrella = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        Planeta rocosoEnLaZona = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.10, 0.646, 2017, "Transit", estrella);
        Planeta subneptunoEnLaZona = new Planeta("Kepler-22 b", 2.4, 9.1, 289.9, 1.0, 2011, "Transit", estrella);
        Planeta rocosoAbrasado = new Planeta("TRAPPIST-1 b", 1.12, 1.37, 1.51, 4.15, 2016, "Transit", estrella);
        Planeta sinEnergia = new Planeta("Sin datos", 0.9, 1.0, 10.0, null, 2020, "Transit", estrella);
        when(planetaRepository.findAllByOrderByNombreAsc())
                .thenReturn(List.of(rocosoEnLaZona, subneptunoEnLaZona, rocosoAbrasado, sinEnergia));

        assertEquals(List.of(rocosoEnLaZona), planetaService.obtenerHabitables());
    }

    @Test
    void paraElegirDestinoVanPrimeroLosDelSistemaSolarDesdeElSolYLuegoLosExoplanetasPorNombre() {
        Estrella sol = SistemaSolar.sol();
        Estrella pegaso51 = new Estrella("51 Peg", 5768.0, 15.47);
        Estrella kepler22 = new Estrella("Kepler-22", 5596.0, 194.4);
        Planeta peg51b = new Planeta("51 Peg b", 14.1, 193.9, 4.23, 506.2, 1995, "Radial Velocity", pegaso51);
        Planeta jupiter = SistemaSolar.nuevoPlaneta(planetaSolar("Júpiter"), sol);
        Planeta kepler22b = new Planeta("Kepler-22 b", 2.4, 9.1, 289.9, 1.0, 2011, "Transit", kepler22);
        Planeta marte = SistemaSolar.nuevoPlaneta(planetaSolar("Marte"), sol);
        Planeta mercurio = SistemaSolar.nuevoPlaneta(planetaSolar("Mercurio"), sol);
        Planeta tierra = SistemaSolar.nuevoPlaneta(planetaSolar("Tierra"), sol);

        // Como los da la base de datos: por nombre
        when(planetaRepository.findAllByOrderByNombreAsc())
                .thenReturn(List.of(peg51b, jupiter, kepler22b, marte, mercurio, tierra));

        assertEquals(List.of(mercurio, tierra, marte, jupiter, peg51b, kepler22b),
                planetaService.obtenerConElSistemaSolarPrimero());
    }

    @Test
    void eliminarUnPlanetaSelladoLanzaExcepcionYNoBorra() {
        Planeta planeta = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.10, 0.646, 2017, "Transit", null);
        when(planetaRepository.findById(1L)).thenReturn(Optional.of(planeta));
        when(selloRepository.existsByPlanetaId(1L)).thenReturn(true);

        assertThrows(OperacionNoPermitidaException.class, () -> planetaService.eliminar(1L));
        verify(planetaRepository, never()).delete(any());
    }

    @Test
    void crearAsignaLaEstrellaElegida() {
        Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.43);
        Planeta planeta = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.10, 0.646, 2017, "Transit", null);
        Planeta guardado;

        when(planetaRepository.existsByNombreIgnoreCase("TRAPPIST-1 e")).thenReturn(false);
        when(estrellaService.obtenerPorId(1L)).thenReturn(trappist1);
        when(planetaRepository.save(planeta)).thenReturn(planeta);

        guardado = planetaService.crear(planeta, 1L);

        assertSame(trappist1, guardado.getEstrella());
    }

    @Test
    void crearConNombreRepetidoLanzaExcepcionYNoGuarda() {
        Planeta planeta = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.10, 0.646, 2017, "Transit", null);
        when(planetaRepository.existsByNombreIgnoreCase("TRAPPIST-1 e")).thenReturn(true);

        assertThrows(NombreDuplicadoException.class, () -> planetaService.crear(planeta, 1L));
        verify(planetaRepository, never()).save(any());
    }

    @Test
    void cambiarLaMasaAManoOlvidaSiEraEstimadaPeroNoTocaElRadio() {
        Planeta guardado = new Planeta("Proxima Cen b", 1.02, 1.055, 11.18, 0.641, 2016, "Radial Velocity", null);
        Planeta editado;

        guardado.setMasaEstimada(true);
        guardado.setRadioEstimado(true);
        editado = new Planeta("Proxima Cen b", 1.02, 1.3, 11.18, 0.641, 2016, "Radial Velocity", null);
        when(planetaRepository.findById(2L)).thenReturn(Optional.of(guardado));
        when(planetaRepository.save(guardado)).thenReturn(guardado);

        planetaService.actualizar(2L, editado, 1L);

        assertNull(guardado.getMasaEstimada());
        assertEquals(true, guardado.getRadioEstimado());
    }

    @Test
    void cambiarElRadioAManoOlvidaSiEraEstimado() {
        Planeta guardado = new Planeta("51 Peg b", 14.1, 150.0, 4.23, 506.2, 1995, "Radial Velocity", null);
        Planeta editado;

        guardado.setMasaEstimada(false);
        guardado.setRadioEstimado(true);
        editado = new Planeta("51 Peg b", 13.0, 150.0, 4.23, 506.2, 1995, "Radial Velocity", null);
        when(planetaRepository.findById(4L)).thenReturn(Optional.of(guardado));
        when(planetaRepository.save(guardado)).thenReturn(guardado);

        planetaService.actualizar(4L, editado, 1L);

        assertEquals(false, guardado.getMasaEstimada());
        assertNull(guardado.getRadioEstimado());
    }

    private static PlanetaSolar planetaSolar(String nombre) {
        return SistemaSolar.PLANETAS.stream()
                .filter(solar -> solar.nombre().equals(nombre))
                .findFirst()
                .orElseThrow();
    }
}
