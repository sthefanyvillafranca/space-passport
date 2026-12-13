package org.app.spacepassport.mcp;

import org.app.spacepassport.glosario.Glosario;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.nasa.Descubierto;
import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.ruta.Ruta;
import org.app.spacepassport.service.BusquedaNasaService;
import org.app.spacepassport.service.ImportacionNasaService;
import org.app.spacepassport.service.PasaporteService;
import org.app.spacepassport.service.SelloService;
import org.app.spacepassport.service.ViajeroService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.mcp.annotation.McpTool;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Las herramientas son Java normal: se prueban sin servidor MCP, con los servicios simulados
@ExtendWith(MockitoExtension.class)
class HerramientasMcpTest {

    private final Pasaporte pasaporte = new Pasaporte(1L, "Viajera de ejemplo", 20, 2006, 60.0, List.of());

    @Mock
    private BusquedaNasaService busquedaNasaService;

    @Mock
    private ImportacionNasaService importacionNasaService;

    @Mock
    private PasaporteService pasaporteService;

    @Mock
    private SelloService selloService;

    @Mock
    private ViajeroService viajeroService;

    @InjectMocks
    private HerramientasMcp herramientas;

    // Claude elige las herramientas por estos nombres: si alguien los cambia, la prueba lo avisa
    @Test
    void ofreceLasDiezHerramientasConSusNombres() {
        Set<String> nombres = Arrays.stream(HerramientasMcp.class.getDeclaredMethods())
                .map(metodo -> metodo.getAnnotation(McpTool.class))
                .filter(Objects::nonNull)
                .map(McpTool::name)
                .collect(Collectors.toSet());

        assertEquals(Set.of("buscar_exoplanetas", "sorprender", "planetas_del_anio", "glosario", "listar_viajeros",
                "ver_pasaporte", "ver_ruta", "ver_tarjeta", "sellar_planeta", "quitar_sello"), nombres);
    }

    @Test
    void quitarSelloBorraElSelloDelViajeroYDevuelveElPasaporte() {
        InOrder orden;

        when(pasaporteService.obtener(1L)).thenReturn(pasaporte);

        assertSame(pasaporte, herramientas.quitarSello(1L, 19L));

        orden = inOrder(selloService, pasaporteService);
        orden.verify(selloService).eliminar(1L, 19L);
        orden.verify(pasaporteService).obtener(1L);
    }

    // Borra: la IA tiene que saber que no se puede deshacer
    @Test
    void quitarSelloEstaMarcadaComoDestructiva() throws NoSuchMethodException {
        McpTool quitar = HerramientasMcp.class.getMethod("quitarSello", Long.class, Long.class)
                .getAnnotation(McpTool.class);

        assertEquals(false, quitar.annotations().readOnlyHint());
        assertEquals(true, quitar.annotations().destructiveHint());
    }

    // 2016: más de 1.500 planetas. A la IA le llega el total de verdad, pero solo los 20 más cercanos
    @Test
    void planetasDelAnioDaElTotalYSoloLosMasCercanos() {
        List<Descubierto> mil = IntStream.rangeClosed(1, 1000)
                .mapToObj(numero -> new Descubierto("Planeta " + numero, "Estrella", null, null, (double) numero,
                        2016, null, null, null, null, null, null, null, null, null, null, null))
                .toList();
        Descubrimientos paraLaIa;

        when(busquedaNasaService.descubiertosEn(2016)).thenReturn(new Descubrimientos(2016, 1532, mil));

        paraLaIa = herramientas.planetasDelAnio(2016);

        assertEquals(1532, paraLaIa.total());
        assertEquals(HerramientasMcp.MAXIMO_DESCUBIERTOS_PARA_LA_IA, paraLaIa.planetas().size());
        assertEquals("Planeta 1", paraLaIa.planetas().get(0).nombre());
    }

    @Test
    void enUnAnioConPocosPlanetasLosDaTodos() {
        List<Descubierto> pocos = List.of(new Descubierto("GJ 849 b", "GJ 849", null, null, 28.7,
                2006, null, null, null, null, null, null, null, null, null, null, null));
        when(busquedaNasaService.descubiertosEn(2006)).thenReturn(new Descubrimientos(2006, 1, pocos));

        assertEquals(pocos, herramientas.planetasDelAnio(2006).planetas());
    }

    @Test
    void verRutaEsLaRutaDelServicioYSoloLee() throws NoSuchMethodException {
        Ruta ruta = new Ruta(List.of(), 0, null, null, null);
        when(pasaporteService.obtenerRuta(1L)).thenReturn(ruta);

        assertSame(ruta, herramientas.verRuta(1L));
        assertEquals(true, HerramientasMcp.class.getMethod("verRuta", Long.class)
                .getAnnotation(McpTool.class).annotations().readOnlyHint());
    }

    // La IA lee las mismas definiciones que la página /glosario, y sin tocar nada
    @Test
    void elGlosarioEsElMismoQueElDeLaPaginaYSoloLee() throws NoSuchMethodException {
        assertSame(Glosario.SECCIONES, herramientas.glosario());
        assertEquals(true, HerramientasMcp.class.getMethod("glosario")
                .getAnnotation(McpTool.class).annotations().readOnlyHint());
    }

    @Test
    void lasHerramientasQueSoloLeenLoIndican() throws NoSuchMethodException {
        Method buscar = HerramientasMcp.class.getMethod("buscarExoplanetas", String.class);
        Method sellar = HerramientasMcp.class.getMethod("sellarPlaneta", Long.class, String.class);

        assertEquals(true, buscar.getAnnotation(McpTool.class).annotations().readOnlyHint());
        assertEquals(false, sellar.getAnnotation(McpTool.class).annotations().readOnlyHint());
    }

    @Test
    void sellarTraeElPlanetaPorSuNombreLoSellaYDevuelveElPasaporte() {
        Pasaporte resultado;
        InOrder orden;

        when(importacionNasaService.importar("TRAPPIST-1 e")).thenReturn(planetaConId(7L));
        when(pasaporteService.obtener(1L)).thenReturn(pasaporte);

        resultado = herramientas.sellarPlaneta(1L, "TRAPPIST-1 e");

        assertSame(pasaporte, resultado);
        orden = inOrder(importacionNasaService, selloService, pasaporteService);
        orden.verify(importacionNasaService).importar("TRAPPIST-1 e");
        orden.verify(selloService).sellar(1L, 7L);
        orden.verify(pasaporteService).obtener(1L);
    }

    @Test
    void verTarjetaUsaElIdDelPlanetaTraidoDeLaNasa() {
        when(importacionNasaService.importar("Teegarden's Star b")).thenReturn(planetaConId(15L));

        herramientas.verTarjeta(2L, "Teegarden's Star b");

        verify(pasaporteService).vistaPrevia(2L, 15L);
    }

    @Test
    void listarViajerosDevuelveSoloSuIdYSuNombre() {
        Viajero viajera = new Viajero("Viajera de prueba", LocalDate.of(2000, 1, 1), 60.0);
        viajera.setId(3L);
        when(viajeroService.obtenerTodos()).thenReturn(List.of(viajera));

        assertEquals(List.of(new Titular(3L, "Viajera de prueba")), herramientas.listarViajeros());
    }

    @Test
    void buscarYSorprenderDelegaEnLaBusquedaDeLaNasa() {
        ResultadoNasa kepler16b = new ResultadoNasa("Kepler-16 b", "Kepler-16", 2011, null);
        when(busquedaNasaService.buscar("Kepler-16")).thenReturn(List.of(kepler16b));
        when(busquedaNasaService.aleatorio()).thenReturn(kepler16b);

        assertEquals(List.of(kepler16b), herramientas.buscarExoplanetas("Kepler-16"));
        assertSame(kepler16b, herramientas.sorprender());
    }

    private static Planeta planetaConId(Long id) {
        Planeta planeta = new Planeta("Planeta", 1.0, 1.0, 10.0, 1.0, 2017, "Transit", null);
        planeta.setId(id);
        return planeta;
    }
}
