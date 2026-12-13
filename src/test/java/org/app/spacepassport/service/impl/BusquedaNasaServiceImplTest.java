package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.CatalogoNasa;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.Descubierto;
import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.repository.PlanetaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusquedaNasaServiceImplTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private ClienteNasa clienteNasa;

    @Mock
    private CatalogoNasa catalogoNasa;

    @Mock
    private PlanetaRepository planetaRepository;

    @Mock
    private RandomGenerator azar;

    private BusquedaNasaServiceImpl busquedaNasaService;

    @BeforeEach
    void crearServicio() {
        busquedaNasaService = new BusquedaNasaServiceImpl(clienteNasa, catalogoNasa, planetaRepository, azar, RELOJ);
    }

    @Test
    void laBusquedaPoneElNombreExactoPrimeroAunqueLaNasaLoDevuelvaDespues() {
        List<ResultadoNasa> resultados;

        when(clienteNasa.consultar(anyString())).thenReturn(List.of(
                soloNombre("Kepler-221 b", "Kepler-221"),
                soloNombre("Kepler-220 c", "Kepler-220"),
                soloNombre("Kepler-22 b", "Kepler-22")));
        when(planetaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());

        resultados = busquedaNasaService.buscar("Kepler-22");

        assertEquals(List.of("Kepler-22 b", "Kepler-220 c", "Kepler-221 b"),
                resultados.stream().map(ResultadoNasa::nombre).toList());
    }

    @Test
    void laBusquedaIndicaLosPlanetasQueYaEstanEnElCatalogo() {
        Planeta existente = new Planeta("Kepler-22 b", 2.1, 9.1, 289.86, 1.01, 2011, "Transit", null);
        existente.setId(9L);
        when(clienteNasa.consultar(anyString())).thenReturn(List.of(soloNombre("Kepler-22 b", "Kepler-22")));
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.of(existente));

        assertEquals(9L, busquedaNasaService.buscar("Kepler-22").get(0).planetaId());
    }

    @Test
    void elSorteoDevuelveElPlanetaQueMarcaElGenerador() {
        ResultadoNasa sorteado;

        when(catalogoNasa.conFichaCompleta()).thenReturn(List.of(
                soloNombre("TRAPPIST-1 e", "TRAPPIST-1"),
                soloNombre("Kepler-16 b", "Kepler-16"),
                soloNombre("HD 189733 b", "HD 189733")));
        when(azar.nextInt(3)).thenReturn(1);
        when(planetaRepository.findByNombreIgnoreCase("Kepler-16 b")).thenReturn(Optional.empty());

        sorteado = busquedaNasaService.aleatorio();

        assertEquals("Kepler-16 b", sorteado.nombre());
        assertNull(sorteado.planetaId());
    }

    @Test
    void sinPlanetasParaSortearLanzaUnErrorDelServicioExterno() {
        when(catalogoNasa.conFichaCompleta()).thenReturn(List.of());

        assertThrows(ServicioExternoException.class, () -> busquedaNasaService.aleatorio());
    }

    @Test
    void losDescubiertosDeUnAnioSalenDelMasCercanoAlMasLejanoYSinDistanciaAlFinal() {
        Descubrimientos descubrimientos;

        when(catalogoNasa.descubiertosEn(1999)).thenReturn(List.of(
                conDistancia("Lejano b", 300.0),
                conDistancia("Sin distancia b", null),
                conDistancia("Cercano b", 15.0)));
        when(planetaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());

        descubrimientos = busquedaNasaService.descubiertosEn(1999);

        assertEquals(1999, descubrimientos.anio());
        assertEquals(List.of("Cercano b", "Lejano b", "Sin distancia b"),
                descubrimientos.planetas().stream().map(Descubierto::nombre).toList());
    }

    @Test
    void cadaDescubiertoTraeSuCuriosidad() {
        when(catalogoNasa.descubiertosEn(1999)).thenReturn(List.of(conDistancia("Cercano b", 3.0)));
        when(planetaRepository.findByNombreIgnoreCase("Cercano b")).thenReturn(Optional.empty());

        assertEquals("Está a solo 9,8 años luz de la Tierra",
                busquedaNasaService.descubiertosEn(1999).planetas().get(0).curiosidad());
    }

    // 2016: la NASA tiene más de 1.500; el resumen incluye todos los planetas, no solo el total
    @Test
    void losDescubiertosIncluyenTodosLosPlanetasYLosOrdenanPorCercania() {
        Descubrimientos descubrimientos;

        when(catalogoNasa.descubiertosEn(2016)).thenReturn(IntStream.rangeClosed(1, 20)
                .mapToObj(numero -> conDistancia("Planeta " + numero, (double) numero))
                .toList());
        when(planetaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());

        descubrimientos = busquedaNasaService.descubiertosEn(2016);

        assertEquals(20, descubrimientos.total());
        assertEquals(20, descubrimientos.planetas().size());
        assertEquals("Planeta 1", descubrimientos.planetas().get(0).nombre());
    }

    @Test
    void unAnioSinDescubrimientosDevuelveTotalCero() {
        Descubrimientos descubrimientos;

        when(catalogoNasa.descubiertosEn(1993)).thenReturn(List.of());

        descubrimientos = busquedaNasaService.descubiertosEn(1993);

        assertEquals(0, descubrimientos.total());
        assertEquals(List.of(), descubrimientos.planetas());
    }

    @Test
    void cadaDescubiertoTraeSuDistanciaEnAniosLuz() {
        when(catalogoNasa.descubiertosEn(1999)).thenReturn(List.of(conDistancia("Cercano b", 3.0)));
        when(planetaRepository.findByNombreIgnoreCase("Cercano b")).thenReturn(Optional.empty());

        assertEquals(9.78468, busquedaNasaService.descubiertosEn(1999).planetas().get(0).distanciaAniosLuz(), 0.00001);
    }

    @Test
    void unDescubiertoSinDistanciaNoTraeAniosLuz() {
        when(catalogoNasa.descubiertosEn(1999)).thenReturn(List.of(conDistancia("Sin distancia b", null)));
        when(planetaRepository.findByNombreIgnoreCase("Sin distancia b")).thenReturn(Optional.empty());

        assertNull(busquedaNasaService.descubiertosEn(1999).planetas().get(0).distanciaAniosLuz());
    }

    // Antes de 1992 no se había confirmado ningún exoplaneta; 2027 todavía no ha llegado según el reloj
    @ParameterizedTest
    @ValueSource(ints = {1985, 1991, 2027})
    void unAnioSinPosiblesDescubrimientosNoPreguntaALaNasa(int anio) {
        Descubrimientos descubrimientos = busquedaNasaService.descubiertosEn(anio);

        assertEquals(anio, descubrimientos.anio());
        assertEquals(0, descubrimientos.total());
        assertEquals(List.of(), descubrimientos.planetas());
        verifyNoInteractions(catalogoNasa, clienteNasa);
    }

    @ParameterizedTest
    @ValueSource(ints = {1992, 2026})
    void elPrimerAnioYElActualSiPreguntanALaNasa(int anio) {
        when(catalogoNasa.descubiertosEn(anio)).thenReturn(List.of(conDistancia("Planeta b", 300.0)));
        when(planetaRepository.findByNombreIgnoreCase("Planeta b")).thenReturn(Optional.empty());

        assertEquals(1, busquedaNasaService.descubiertosEn(anio).total());
    }

    // Kepler-22 b: "Mass", pero la NASA solo dice que es como mucho 9,1 Tierras (pl_bmasselim = 1)
    @Test
    void cadaDescubiertoDiceSiSuMasaEsUnLimite() {
        PlanetaNasa kepler22b = new PlanetaNasa("Kepler-22 b", "Kepler-22", 2.1, 9.1, 289.863876, 1.013, 5596.0,
                194.642, null, null, 2011, "2011-12", "Transit", "Mass", "Bonomo et al. 2023", 1, 0);
        Descubierto descubierto;

        when(catalogoNasa.descubiertosEn(2011)).thenReturn(List.of(kepler22b));
        when(planetaRepository.findByNombreIgnoreCase("Kepler-22 b")).thenReturn(Optional.empty());

        descubierto = busquedaNasaService.descubiertosEn(2011).planetas().get(0);

        assertEquals(true, descubierto.masaEstimada());
        assertEquals(true, descubierto.masaMaxima());
        assertEquals(false, descubierto.radioEstimado());
    }

    private static PlanetaNasa soloNombre(String nombre, String estrella) {
        return new PlanetaNasa(nombre, estrella, null, null, null, null, null, null, null, null, 2014, null, null, null, null);
    }

    private static PlanetaNasa conDistancia(String nombre, Double distancia) {
        return new PlanetaNasa(nombre, "Estrella", null, null, null, null, null, distancia, null, null, 1999, null,
                null, null, null);
    }
}
