package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImportacionNasaServiceImplTest {

    // Datos reales de Kepler-22 b en NASA Exoplanet Archive (tabla pscomppars)
    private static final PlanetaNasa KEPLER_22_B = new PlanetaNasa(
            "Kepler-22 b", "Kepler-22", 2.1, 9.1, 289.863876, 1.013, 5596.0, 194.642,
            289.2172051, 47.8841427, 2011, "Transit");

    @Mock
    private ClienteNasa clienteNasa;

    @Mock
    private PlanetaRepository planetaRepository;

    @Mock
    private EstrellaRepository estrellaRepository;

    @InjectMocks
    private ImportacionNasaServiceImpl importacionNasaService;

    @Test
    void laBusquedaPoneElNombreExactoPrimeroAunqueLaNasaLoDevuelvaDespues() {
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(
                soloNombre("Kepler-221 b", "Kepler-221"),
                soloNombre("Kepler-220 c", "Kepler-220"),
                soloNombre("Kepler-22 b", "Kepler-22")));
        when(planetaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());

        List<ResultadoNasa> resultados = importacionNasaService.buscar("Kepler-22");

        assertEquals(List.of("Kepler-22 b", "Kepler-220 c", "Kepler-221 b"),
                resultados.stream().map(ResultadoNasa::nombre).toList());
    }

    @Test
    void laBusquedaIndicaLosPlanetasQueYaEstanEnElCatalogo() {
        Planeta existente = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        existente.setId(9L);
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(soloNombre("Kepler-22 b", "Kepler-22")));
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.of(existente));

        assertEquals(9L, importacionNasaService.buscar("Kepler-22").get(0).planetaId());
    }

    @Test
    void importarUnPlanetaNuevoCreaTambienSuEstrella() {
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22")).thenReturn(Optional.empty());
        when(estrellaRepository.save(any(Estrella.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Planeta planeta = importacionNasaService.importar("Kepler-22 b");

        assertEquals("Kepler-22 b", planeta.getNombre());
        assertEquals(289.863876, planeta.getPeriodoOrbital());
        assertEquals("Kepler-22", planeta.getEstrella().getNombre());
        assertEquals(194.642, planeta.getEstrella().getDistancia());
        assertEquals(289.2172051, planeta.getEstrella().getAscensionRecta());
        assertEquals(47.8841427, planeta.getEstrella().getDeclinacion());
    }

    @Test
    void importarCompletaLaPosicionDeUnaEstrellaQueNoLaTenia() {
        Estrella sinPosicion = new Estrella("Kepler-22", 5596.0, 194.642);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22")).thenReturn(Optional.of(sinPosicion));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        importacionNasaService.importar("Kepler-22 b");

        assertEquals(289.2172051, sinPosicion.getAscensionRecta());
        assertEquals(47.8841427, sinPosicion.getDeclinacion());
    }

    @Test
    void importarReutilizaLaEstrellaSiYaExiste() {
        Estrella kepler22 = new Estrella("Kepler-22", 5596.0, 194.642);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22")).thenReturn(Optional.of(kepler22));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Planeta planeta = importacionNasaService.importar("Kepler-22 b");

        assertSame(kepler22, planeta.getEstrella());
        verify(estrellaRepository, never()).save(any());
    }

    @Test
    void importarUnPlanetaQueYaEstaDevuelveElExistenteSinLlamarALaNasa() {
        Planeta existente = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.of(existente));

        assertSame(existente, importacionNasaService.importar("Kepler-22 b"));
        verify(clienteNasa, never()).consultar(anyString());
    }

    @Test
    void importarUnNombreQueLaNasaNoTieneLanzaExcepcion() {
        when(planetaRepository.findByNombreIgnoreCase("Planeta inventado")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of());

        assertThrows(RecursoNoEncontradoException.class, () -> importacionNasaService.importar("Planeta inventado"));
    }

    private static PlanetaNasa soloNombre(String nombre, String estrella) {
        return new PlanetaNasa(nombre, estrella, null, null, null, null, null, null, null, null, 2014, null);
    }
}
