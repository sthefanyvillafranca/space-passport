package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImportacionNasaServiceImplTest {

    // Datos reales de NASA Exoplanet Archive (tabla pscomppars)
    private static final PlanetaNasa KEPLER_22_B = new PlanetaNasa(
            "Kepler-22 b", "Kepler-22", 2.1, 9.1, 289.863876, 1.013, 5596.0, 194.642,
            289.2172051, 47.8841427, 2011, null, "Transit", "Mass",
            "<a refstr=BONOMO_ET_AL_2023 href=https://ui.adsabs.harvard.edu/abs/2023A&A...677A..33B/abstract"
                    + " target=ref>Bonomo et al. 2023</a>", 1, 0);
    private static final PlanetaNasa TEEGARDENS_STAR_B = new PlanetaNasa(
            "Teegarden's Star b", "Teegarden's Star", 1.05, 1.16, 4.90634, 1.08, 3034.0, 3.83078,
            43.2691449, 16.8649024, 2019, null, "Radial Velocity", "Msini",
            "<a refstr=CALCULATED_VALUE href=/docs/pscp_calc.html target=_blank>Calculated Value</a>");

    @Mock
    private ClienteNasa clienteNasa;

    @Mock
    private PlanetaRepository planetaRepository;

    @Mock
    private EstrellaRepository estrellaRepository;

    // Con un gestor simulado, la transacción no abre ninguna conexión: solo ejecuta el guardado
    @Mock
    private PlatformTransactionManager gestorTransacciones;

    private ImportacionNasaServiceImpl importacionNasaService;

    @BeforeEach
    void crearServicio() {
        importacionNasaService = new ImportacionNasaServiceImpl(
                clienteNasa, planetaRepository, estrellaRepository, gestorTransacciones);
    }

    @Test
    void importarUnPlanetaNuevoCreaTambienSuEstrella() {
        Planeta planeta;

        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22")).thenReturn(Optional.empty());
        when(estrellaRepository.save(any(Estrella.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        planeta = importacionNasaService.importar("Kepler-22 b");

        assertEquals("Kepler-22 b", planeta.getNombre());
        assertEquals(289.863876, planeta.getPeriodoOrbital());
        assertEquals("Kepler-22", planeta.getEstrella().getNombre());
        assertEquals(194.642, planeta.getEstrella().getDistancia());
        assertEquals(289.2172051, planeta.getEstrella().getAscensionRecta());
        assertEquals(47.8841427, planeta.getEstrella().getDeclinacion());
        // "Mass", pero la NASA solo dice que es como mucho 9,1 Tierras (pl_bmasselim = 1)
        assertTrue(planeta.getMasaEstimada());
        assertTrue(planeta.getMasaMaxima());
        assertFalse(planeta.getMasaMinima());
        assertFalse(planeta.getRadioEstimado());
        assertFalse(planeta.getRadioMinimo());
    }

    @Test
    void importarGuardaQueLaMasaYElRadioSonEstimados() {
        Planeta planeta;

        when(planetaRepository.findByNombreIgnoreCase("Teegarden's Star b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(TEEGARDENS_STAR_B));
        when(estrellaRepository.findByNombreIgnoreCase("Teegarden's Star")).thenReturn(Optional.empty());
        when(estrellaRepository.save(any(Estrella.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        planeta = importacionNasaService.importar("Teegarden's Star b");

        assertEquals("Teegarden's Star b", planeta.getNombre());
        assertTrue(planeta.getMasaEstimada());
        assertTrue(planeta.getMasaMinima());
        assertTrue(planeta.getRadioEstimado());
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
        Planeta planeta;

        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22")).thenReturn(Optional.of(kepler22));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        planeta = importacionNasaService.importar("Kepler-22 b");

        assertSame(kepler22, planeta.getEstrella());
        verify(estrellaRepository, never()).save(any());
    }

    @Test
    void importarUnPlanetaQueYaEstaDevuelveElExistenteSinLlamarALaNasa() {
        Planeta existente = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        existente.setMasaEstimada(true);
        existente.setMasaMinima(false);
        existente.setMasaMaxima(true);
        existente.setRadioEstimado(false);
        existente.setRadioMinimo(false);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.of(existente));

        assertSame(existente, importacionNasaService.importar("Kepler-22 b"));
        verify(clienteNasa, never()).consultar(anyString());
    }

    @Test
    void importarUnPlanetaQueYaEstabaSinProcedenciaLaCompletaConLaNasa() {
        Planeta antiguo = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.of(antiguo));
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertSame(antiguo, importacionNasaService.importar("Kepler-22 b"));
        assertEquals(KEPLER_22_B.masaEstimada(), antiguo.getMasaEstimada());
        assertEquals(KEPLER_22_B.radioEstimado(), antiguo.getRadioEstimado());
        verify(planetaRepository).save(antiguo);
    }

    // Importado antes de guardar masaMinima: se sabe que la masa es estimada, pero no si es un mínimo
    @Test
    void importarUnPlanetaConMasaEstimadaSinSaberSiEsMinimaLeVuelveAPreguntarALaNasa() {
        Planeta antiguo = new Planeta("Teegarden's Star b", 1.05, 1.16, 4.90634, 1.08, 2019, "Radial Velocity", null);
        antiguo.setMasaEstimada(true);
        antiguo.setRadioEstimado(true);
        when(planetaRepository.findByNombreIgnoreCase("Teegarden's Star b")).thenReturn(Optional.of(antiguo));
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(TEEGARDENS_STAR_B));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        importacionNasaService.importar("Teegarden's Star b");

        assertTrue(antiguo.getMasaMinima());
        verify(planetaRepository).save(antiguo);
    }

    // Antes de leer pl_bmasselim, la masa de Kepler-22 b se guardó como medida: era un límite superior
    @Test
    void importarUnPlanetaConUnaMasaMedidaDeAntesCompruebaSiEraUnLimite() {
        Planeta antiguo = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        antiguo.setMasaEstimada(false);
        antiguo.setRadioEstimado(false);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.of(antiguo));
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        importacionNasaService.importar("Kepler-22 b");

        assertTrue(antiguo.getMasaEstimada());
        assertTrue(antiguo.getMasaMaxima());
        verify(planetaRepository).save(antiguo);
    }

    // "Júpiter" lleva tilde y la NASA no la acepta, pero está en el catálogo con todo medido: no hace falta preguntar
    @Test
    void importarUnPlanetaDelSistemaSolarLoDaDelCatalogoAunqueLleveTilde() {
        Planeta jupiter = SistemaSolar.nuevoPlaneta(SistemaSolar.PLANETAS.get(4), SistemaSolar.sol());
        when(planetaRepository.findByNombreIgnoreCase("Júpiter")).thenReturn(Optional.of(jupiter));

        assertSame(jupiter, importacionNasaService.importar("Júpiter"));
        verify(clienteNasa, never()).consultar(anyString());
    }

    @Test
    void importarUnPlanetaConTodaLaProcedenciaNoVuelveAPreguntar() {
        Planeta completo = new Planeta("Teegarden's Star b", 1.05, 1.16, 4.90634, 1.08, 2019, "Radial Velocity", null);
        completo.setMasaEstimada(true);
        completo.setMasaMinima(true);
        completo.setMasaMaxima(false);
        completo.setRadioEstimado(true);
        completo.setRadioMinimo(false);
        when(planetaRepository.findByNombreIgnoreCase("Teegarden's Star b")).thenReturn(Optional.of(completo));

        importacionNasaService.importar("Teegarden's Star b");

        verify(clienteNasa, never()).consultar(anyString());
    }

    @Test
    void alCompletarProcedenciasSoloPreguntaPorLosQueLesFaltaYCuentaLosCompletados() {
        Planeta antiguo = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        Planeta completo = SistemaSolar.nuevoPlaneta(SistemaSolar.PLANETAS.get(3), SistemaSolar.sol());
        when(planetaRepository.findAll()).thenReturn(List.of(completo, antiguo));
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals(1, importacionNasaService.completarProcedencias());
        assertTrue(antiguo.getMasaMaxima());
        verify(clienteNasa, times(1)).consultar(anyString());
    }

    // Sin red, cada pregunta tardaría en fallar: a la primera se para, y el resto se intenta la próxima vez
    @Test
    void alCompletarProcedenciasSiLaNasaNoRespondeSePara() {
        Planeta uno = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        Planeta otro = new Planeta("Teegarden's Star b", 1.05, 1.16, 4.90634, 1.08, 2019, "Radial Velocity", null);
        when(planetaRepository.findAll()).thenReturn(List.of(uno, otro));
        when(clienteNasa.consultar(anyString()))
                .thenThrow(new ServicioExternoException("No se ha podido consultar la NASA", null));

        assertEquals(0, importacionNasaService.completarProcedencias());
        verify(clienteNasa, times(1)).consultar(anyString());
    }

    // Un planeta creado a mano con un nombre que la NASA no acepta se salta, y se sigue con los demás
    @Test
    void alCompletarProcedenciasUnNombreQueLaNasaNoAceptaSeSalta() {
        Planeta aMano = new Planeta("Planeta de Begoña", 1.0, 1.0, 10.0, 1.0, 2020, null, null);
        Planeta antiguo = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        when(planetaRepository.findAll()).thenReturn(List.of(aMano, antiguo));
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        assertEquals(1, importacionNasaService.completarProcedencias());
        verify(clienteNasa, times(1)).consultar(anyString());
    }

    // Otra petición guardó el mismo planeta entre la búsqueda y el INSERT: salta la restricción única de la tabla
    @Test
    void importarALaVezQueOtraPeticionDevuelveElPlanetaQueYaSeGuardo() {
        Planeta guardadoPorLaOtra = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b"))
                .thenReturn(Optional.empty(), Optional.of(guardadoPorLaOtra));
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22"))
                .thenReturn(Optional.of(new Estrella("Kepler-22", 5596.0, 194.642)));
        when(planetaRepository.save(any(Planeta.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry 'Kepler-22 b' for key 'planeta'"));

        assertSame(guardadoPorLaOtra, importacionNasaService.importar("Kepler-22 b"));
        verify(planetaRepository, times(1)).save(any());
    }

    // Otra petición guardó a la vez otro planeta del mismo sistema: lo repetido es la estrella, no el planeta
    @Test
    void importarALaVezQueOtroPlanetaDeLaMismaEstrellaLaReutiliza() {
        Estrella guardadaPorLaOtra = new Estrella("Kepler-22", 5596.0, 194.642, 289.2172051, 47.8841427);
        Planeta planeta;

        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(KEPLER_22_B));
        when(estrellaRepository.findByNombreIgnoreCase("Kepler-22"))
                .thenReturn(Optional.empty(), Optional.of(guardadaPorLaOtra));
        when(estrellaRepository.save(any(Estrella.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry 'Kepler-22' for key 'estrella'"));
        when(planetaRepository.save(any(Planeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        planeta = importacionNasaService.importar("Kepler-22 b");

        assertEquals("Kepler-22 b", planeta.getNombre());
        assertSame(guardadaPorLaOtra, planeta.getEstrella());
    }

    @Test
    void importarUnNombreQueLaNasaNoTieneLanzaExcepcion() {
        when(planetaRepository.findByNombreIgnoreCase("Planeta inventado")).thenReturn(Optional.empty());
        when(clienteNasa.consultar(anyString())).thenReturn(List.of());

        assertThrows(RecursoNoEncontradoException.class, () -> importacionNasaService.importar("Planeta inventado"));
    }
}
