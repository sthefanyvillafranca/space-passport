package org.app.spacepassport.ruta;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Datos reales de NASA Exoplanet Archive; valores de referencia calculados aparte con Python
class CalculadoraRutaTest {

    private final CalculadoraRuta calculadora = new CalculadoraRuta();

    private final Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.42988881, 346.6263919, -5.0434618);
    private final Estrella proximaCen = new Estrella("Proxima Cen", 2900.0, 1.30119, 217.3934657, -62.6761821);
    private final Planeta trappist1e = planeta("TRAPPIST-1 e", trappist1);
    private final Planeta proximaCenB = planeta("Proxima Cen b", proximaCen);

    @Test
    void sinSellosNoHayTramos() {
        Ruta ruta = calculadora.calcular(List.of());

        assertTrue(ruta.tramos().isEmpty());
        assertEquals(0, ruta.escalas());
        assertNull(ruta.distanciaTotalAniosLuz());
        assertNull(ruta.distanciaDirectaAniosLuz());
    }

    @Test
    void elPrimerTramoSaleDeLaTierra() {
        TramoRuta primero = calculadora.calcular(List.of(trappist1e)).tramos().get(0);

        assertEquals("Tierra", primero.origen());
        assertEquals("TRAPPIST-1 e", primero.destino());
        assertEquals(40.54, primero.distanciaAniosLuz(), 0.01);
        assertFalse(primero.mismoSistema());
    }

    @Test
    void viajeConUnaEscalaEnTrappist1HastaProximaCen() {
        Ruta ruta = calculadora.calcular(List.of(trappist1e, proximaCenB));

        assertEquals(2, ruta.tramos().size());
        assertEquals(1, ruta.escalas());
        assertEquals(41.64, ruta.tramos().get(1).distanciaAniosLuz(), 0.01);
        assertEquals(82.18, ruta.distanciaTotalAniosLuz(), 0.01);
        assertEquals(4.24, ruta.distanciaDirectaAniosLuz(), 0.01);
    }

    @Test
    void elViajeTotalEsLaSumaDeLosTramos() {
        Ruta ruta = calculadora.calcular(List.of(trappist1e, proximaCenB));

        double sumaTramos = ruta.tramos().get(0).viajeEnAnios() + ruta.tramos().get(1).viajeEnAnios();
        assertEquals(sumaTramos, ruta.viajeTotalEnAnios(), 0.001);
    }

    @Test
    void dosPlanetasDeLaMismaEstrellaNoTienenDistanciaEntreEllos() {
        Ruta ruta = calculadora.calcular(List.of(trappist1e, planeta("TRAPPIST-1 f", trappist1)));

        TramoRuta tramo = ruta.tramos().get(1);
        assertTrue(tramo.mismoSistema());
        assertEquals(0.0, tramo.distanciaAniosLuz());
    }

    @Test
    void sinPosicionDeUnaEstrellaEseTramoYElTotalQuedanVacios() {
        Planeta sinPosicion = planeta("Planeta", new Estrella("Sin posición", 5000.0, 20.0));

        Ruta ruta = calculadora.calcular(List.of(trappist1e, sinPosicion));

        assertEquals(40.54, ruta.tramos().get(0).distanciaAniosLuz(), 0.01);
        assertNull(ruta.tramos().get(1).distanciaAniosLuz());
        assertNull(ruta.distanciaTotalAniosLuz());
    }

    @Test
    void desdeLaTierraBastaLaDistanciaAunqueFalteLaPosicion() {
        Planeta sinPosicion = planeta("Planeta", new Estrella("Sin posición", 5000.0, 20.0));

        assertEquals(65.23, calculadora.calcular(List.of(sinPosicion)).tramos().get(0).distanciaAniosLuz(), 0.01);
    }

    @Test
    void irAMarteNoEsUnViajeEntreEstrellas() {
        Ruta ruta = calculadora.calcular(List.of(planeta("Marte", SistemaSolar.sol())));

        TramoRuta tramo = ruta.tramos().get(0);
        assertTrue(tramo.mismoSistema());
        assertEquals("Sistema solar", tramo.sistemaDestino());
        // 0 exacto: aunque el Sol esté a 1 UA, es el mismo sistema que la Tierra
        assertEquals(0.0, ruta.distanciaTotalAniosLuz());
        // ni "directo: 0 años luz" ni dividir entre 0 al comparar con las escalas
        assertNull(ruta.distanciaDirectaAniosLuz());
    }

    @Test
    void deMarteATrappist1SeCuentaDesdeElSol() {
        Ruta ruta = calculadora.calcular(List.of(planeta("Marte", SistemaSolar.sol()), trappist1e));

        assertEquals(40.54, ruta.tramos().get(1).distanciaAniosLuz(), 0.01);
        assertEquals(40.54, ruta.distanciaTotalAniosLuz(), 0.01);
        assertEquals(40.54, ruta.distanciaDirectaAniosLuz(), 0.01);
    }

    private static Planeta planeta(String nombre, Estrella estrella) {
        return new Planeta(nombre, 1.0, 1.0, 10.0, 1.0, 2017, "Transit", estrella);
    }
}
