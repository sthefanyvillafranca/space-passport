package org.app.spacepassport.sistemasolar;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Comprueba que los datos copiados de la NASA cuadran entre sí: si uno se copió mal, la física lo delata
class SistemaSolarTest {

    @Test
    void sonLosOchoPlanetas() {
        assertEquals(8, SistemaSolar.PLANETAS.size());
    }

    // En un planeta rocoso, masa / radio² tiene que dar la gravedad que mide la NASA (su giro apenas cuenta)
    @ParameterizedTest
    @ValueSource(strings = {"Mercurio", "Venus", "Tierra", "Marte"})
    void enLosRocososLaGravedadMedidaCuadraConMasaYRadio(String nombre) {
        PlanetaSolar planeta = buscar(nombre);

        assertEquals(planeta.gravedad(), planeta.masa() / (planeta.radio() * planeta.radio()), 0.01);
    }

    // Saturno da una vuelta en unas 10,7 horas: en su ecuador el giro "aligera" y la gravedad medida es menor
    @Test
    void enSaturnoElGiroSeNota() {
        PlanetaSolar saturno = buscar("Saturno");

        double sinGiro = saturno.masa() / (saturno.radio() * saturno.radio());
        assertEquals(1.07, sinGiro, 0.01);
        assertEquals(0.916, saturno.gravedad());
    }

    // La energía baja con el cuadrado de la distancia: Marte, a 1,52 veces la distancia de la Tierra, recibe 0,43
    @Test
    void energiaRecibidaSegunLaDistanciaAlSol() {
        assertEquals(1.0, buscar("Tierra").energiaRecibida(), 1e-12);
        assertEquals(0.4307, buscar("Marte").energiaRecibida(), 0.0001);
        assertEquals(1.911, buscar("Venus").energiaRecibida(), 0.001);
    }

    // Perseverance: del 30 de julio de 2020 al 18 de febrero de 2021
    @Test
    void elViajeDeUnaMisionSeCuentaEnDias() {
        assertEquals(203, buscar("Marte").mision().diasDeViaje());
    }

    @Test
    void soloLaTierraEstaHabitadaYNoTieneDistanciaNiMision() {
        PlanetaSolar tierra = buscar("Tierra");

        assertTrue(tierra.esLaTierra());
        assertTrue(tierra.habitado());
        assertEquals(1, SistemaSolar.PLANETAS.stream().filter(PlanetaSolar::habitado).count());
        assertEquals(null, tierra.mision());
    }

    @Test
    void unPlanetaDelSolEsDelSistemaSolar() {
        Planeta marte = new Planeta("marte", 0.532, 0.107, 687.0, 0.43, null, null, SistemaSolar.sol());

        assertTrue(SistemaSolar.de(marte).isPresent());
    }

    // Un planeta creado a mano que se llame "Marte" no es Marte si no gira alrededor del Sol
    @Test
    void unMarteDeOtraEstrellaNoEsDelSistemaSolar() {
        Planeta otro = new Planeta("Marte", 1.0, 1.0, 10.0, 1.0, 2020, "Transit", new Estrella("Otra", 5000.0, 10.0));

        assertFalse(SistemaSolar.de(otro).isPresent());
    }

    @Test
    void unPlanetaNuevoDelSistemaSolarEstaTodoMedido() {
        Planeta jupiter = SistemaSolar.nuevoPlaneta(buscar("Júpiter"), SistemaSolar.sol());

        assertFalse(jupiter.getMasaEstimada());
        assertFalse(jupiter.getMasaMinima());
        assertFalse(jupiter.getMasaMaxima());
        assertFalse(jupiter.getRadioEstimado());
        assertFalse(jupiter.getRadioMinimo());
        assertEquals(11.21, jupiter.getRadio());
    }

    private static PlanetaSolar buscar(String nombre) {
        return SistemaSolar.PLANETAS.stream().filter(p -> p.nombre().equals(nombre)).findFirst().orElseThrow();
    }
}
