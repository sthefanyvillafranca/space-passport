package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Posiciones reales de NASA Exoplanet Archive (ra, dec y sy_dist)
class PosicionTest {

    private static final double TOLERANCIA = 0.0001;

    private final Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.42988881, 346.6263919, -5.0434618);
    private final Estrella proximaCen = new Estrella("Proxima Cen", 2900.0, 1.30119, 217.3934657, -62.6761821);

    @Test
    void laDistanciaDesdeLaTierraCoincideConLaDistanciaDeLaNasa() {
        assertEquals(12.42988881, Posicion.de(trappist1).orElseThrow().distanciaA(Posicion.TIERRA), TOLERANCIA);
    }

    // Valor de referencia calculado aparte con Python a partir de los mismos datos
    @Test
    void distanciaEntreTrappist1YProximaCen() {
        Posicion trappist = Posicion.de(trappist1).orElseThrow();
        Posicion proxima = Posicion.de(proximaCen).orElseThrow();

        assertEquals(12.7681, trappist.distanciaA(proxima), TOLERANCIA);
    }

    @Test
    void dosEstrellasEnLaMismaDireccionEstanALaDiferenciaDeSusDistancias() {
        Posicion cerca = Posicion.de(new Estrella("Cerca", null, 10.0, 120.0, 30.0)).orElseThrow();
        Posicion lejos = Posicion.de(new Estrella("Lejos", null, 25.0, 120.0, 30.0)).orElseThrow();

        assertEquals(15.0, cerca.distanciaA(lejos), TOLERANCIA);
    }

    @Test
    void dosEstrellasEnDireccionesOpuestasEstanALaSumaDeSusDistancias() {
        Posicion norte = Posicion.de(new Estrella("Norte", null, 10.0, 0.0, 90.0)).orElseThrow();
        Posicion sur = Posicion.de(new Estrella("Sur", null, 25.0, 0.0, -90.0)).orElseThrow();

        assertEquals(35.0, norte.distanciaA(sur), TOLERANCIA);
    }

    @Test
    void sinAscensionRectaNoHayPosicion() {
        assertTrue(Posicion.de(new Estrella("Sin posición", 2566.0, 12.43)).isEmpty());
    }
}
