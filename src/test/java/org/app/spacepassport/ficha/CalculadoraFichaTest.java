package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Datos reales de NASA Exoplanet Archive (tabla pscomppars)
class CalculadoraFichaTest {

    private final CalculadoraFicha calculadora = new CalculadoraFicha();
    private final DatosViajero viajera = DatosViajero.desdeEdad(20, 60.0);

    private final Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.42988881);
    private final Planeta trappist1e =
            new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit", trappist1);

    private final Estrella peg51 = new Estrella("51 Peg", 5761.0, 15.4614);
    private final Planeta peg51b =
            new Planeta("51 Peg b", 14.1, 193.87532827, 4.2307966, 506.1775, 1995, "Radial Velocity", peg51);

    @Test
    void edadEnTrappist1e() {
        assertEquals(1197.34, calculadora.calcular(trappist1e, viajera).edadEnElPlaneta(), 0.01);
    }

    @Test
    void gravedadYPesoEnTrappist1e() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(0.8176, ficha.gravedad(), 0.0001);
        assertEquals(49.05, ficha.pesoEnElPlaneta(), 0.01);
    }

    @Test
    void distanciaYViajeHastaTrappist1e() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(40.54, ficha.distanciaAniosLuz(), 0.01);
        assertEquals(714_931, ficha.viajeEnAnios(), 50);
    }

    @Test
    void trappist1eEsRocosoYHabitable() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(TipoPlaneta.ROCOSO, ficha.tipo());
        assertTrue(ficha.enZonaHabitable());
        assertTrue(ficha.habitable());
    }

    @Test
    void peg51bEsGiganteGaseosoYNoHabitable() {
        Ficha ficha = calculadora.calcular(peg51b, viajera);

        assertEquals(TipoPlaneta.GIGANTE_GASEOSO, ficha.tipo());
        assertFalse(ficha.enZonaHabitable());
        assertFalse(ficha.habitable());
    }

    @Test
    void unGiganteGaseosoEnLaZonaHabitableNoEsHabitable() {
        // HD 20782 b: recibe 0,69 veces la energía de la Tierra, pero mide 13,6 radios terrestres
        Planeta hd20782b = new Planeta("HD 20782 b", 13.6, 472.83, 597.0643, 0.6863, 2006, "Radial Velocity",
                new Estrella("HD 20782", 5782.13, 35.9864));

        Ficha ficha = calculadora.calcular(hd20782b, viajera);

        assertTrue(ficha.enZonaHabitable());
        assertFalse(ficha.habitable());
    }

    @Test
    void enLaZonaHabitableSinRadioNoSeSabeSiEsHabitable() {
        Planeta sinRadio = new Planeta("Sin radio", null, 0.692, 6.101013, 0.646, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(sinRadio, viajera);

        assertTrue(ficha.enZonaHabitable());
        assertNull(ficha.habitable());
    }

    @Test
    void conMasaYRadioMedidosElPesoNoEsEstimado() {
        trappist1e.setMasaEstimada(false);
        trappist1e.setRadioEstimado(false);

        assertFalse(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void conLaMasaEstimadaElPesoEsEstimado() {
        trappist1e.setMasaEstimada(true);
        trappist1e.setRadioEstimado(false);

        assertTrue(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void conElRadioEstimadoElPesoEsEstimadoAunqueNoSeSepaLaMasa() {
        trappist1e.setRadioEstimado(true);

        assertTrue(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void sinSaberDeDondeSalenMasaYRadioNoSeSabeSiElPesoEsEstimado() {
        trappist1e.setMasaEstimada(false);

        assertNull(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void sinMasaNoHayGravedadNiPesoPeroSiEdad() {
        Planeta sinMasa = new Planeta("Sin masa", 0.92, null, 6.101013, 0.646, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(sinMasa, viajera);

        assertNull(ficha.gravedad());
        assertNull(ficha.pesoEnElPlaneta());
        assertEquals(1197.34, ficha.edadEnElPlaneta(), 0.01);
    }

    @Test
    void sinDistanciaDeLaEstrellaNoHayDistanciaNiViaje() {
        Estrella sinDistancia = new Estrella("Sin distancia", 2566.0, null);
        Planeta planeta = new Planeta("Planeta", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit", sinDistancia);

        Ficha ficha = calculadora.calcular(planeta, viajera);

        assertNull(ficha.distanciaAniosLuz());
        assertNull(ficha.viajeEnAnios());
    }

    @Test
    void sinEnergiaRecibidaNoSeSabeSiEsHabitable() {
        Planeta planeta = new Planeta("Planeta", 0.92, 0.692, 6.101013, null, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(planeta, viajera);

        assertNull(ficha.enZonaHabitable());
        assertNull(ficha.habitable());
    }
}
