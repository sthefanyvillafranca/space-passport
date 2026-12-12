package org.app.spacepassport.ficha;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Zona habitable conservadora de Kopparapu et al. 2014: de 0,356 a 1,107 veces la energía de la Tierra
// alrededor del Sol; alrededor de una estrella de 2.600 K, de 0,223 a 0,913
class EspacioTest {

    private static final double SOL = 5780;
    private static final double ENANA_ROJA = 2600;
    private static final double ESTRELLA_CALIENTE = 7200;

    // Los dos bordes cuentan como dentro de la zona
    @ParameterizedTest
    @ValueSource(doubles = {0.356, 0.646, 1.0, 1.107})
    void dentroDeLaZonaHabitableDelSol(double energiaRecibida) {
        assertTrue(Espacio.enZonaHabitable(energiaRecibida, SOL));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.355, 1.108, 506.1775})
    void fueraDeLaZonaHabitableDelSol(double energiaRecibida) {
        assertFalse(Espacio.enZonaHabitable(energiaRecibida, SOL));
    }

    @Test
    void alrededorDeUnaEnanaRojaLaZonaRecibeMenosEnergia() {
        // lo que recibe la Tierra ya es demasiado: se desbocaría el efecto invernadero
        assertFalse(Espacio.enZonaHabitable(1.0, ENANA_ROJA));
        // y con menos de lo que recibe Marte (0,43) todavía no se congela
        assertTrue(Espacio.enZonaHabitable(0.3, ENANA_ROJA));
    }

    @Test
    void alrededorDeUnaEstrellaCalienteLaZonaRecibeMasEnergia() {
        assertTrue(Espacio.enZonaHabitable(1.2, ESTRELLA_CALIENTE));
        assertFalse(Espacio.enZonaHabitable(0.4, ESTRELLA_CALIENTE));
    }

    // Fuera de 2.600–7.200 K, donde vale el ajuste, se usa el borde más cercano
    @ParameterizedTest
    @ValueSource(doubles = {0.2, 0.25, 0.9, 0.95})
    void unaEstrellaMasFriaQueElAjusteUsaSuBordeFrio(double energiaRecibida) {
        // TRAPPIST-1: 2.566 K
        assertEquals(Espacio.enZonaHabitable(energiaRecibida, ENANA_ROJA), Espacio.enZonaHabitable(energiaRecibida, 2566.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.4, 0.45, 1.25, 1.35})
    void unaEstrellaMasCalienteQueElAjusteUsaSuBordeCaliente(double energiaRecibida) {
        assertEquals(Espacio.enZonaHabitable(energiaRecibida, ESTRELLA_CALIENTE),
                Espacio.enZonaHabitable(energiaRecibida, 9500.0));
    }

    @Test
    void sinEnergiaOSinTemperaturaDeLaEstrellaNoSeSabe() {
        assertNull(Espacio.enZonaHabitable(null, SOL));
        assertNull(Espacio.enZonaHabitable(1.0, null));
    }

    @Test
    void laZonaHabitableDeUnaEstrellaTieneSusDosBordes() {
        ZonaHabitable delSol = Espacio.zonaHabitable(SOL);

        assertEquals(0.356, delSol.desde(), 1e-12);
        assertEquals(1.107, delSol.hasta(), 1e-12);
        assertEquals(0.223, Espacio.zonaHabitable(ENANA_ROJA).desde(), 0.001);
        assertEquals(0.913, Espacio.zonaHabitable(ENANA_ROJA).hasta(), 0.001);
        assertNull(Espacio.zonaHabitable(null));
    }

    // Datos reales de la NASA: energía recibida, radio y temperatura de la estrella
    @Test
    void elMotivoDicePorQueNoEsHabitable() {
        // Teegarden's Star b: recibe 1,08 y el borde interior de su estrella está en 0,92
        assertEquals(MotivoHabitable.DEMASIADA_ENERGIA, Espacio.motivoHabitable(1.08, 1.05, 3034.0));
        // TRAPPIST-1 h: recibe 0,144 y su zona empieza en 0,22
        assertEquals(MotivoHabitable.DEMASIADO_POCA_ENERGIA, Espacio.motivoHabitable(0.144, 0.755, 2566.0));
        // Kepler-22 b: en la zona, pero mide 2,1 radios terrestres
        assertEquals(MotivoHabitable.DEMASIADO_GRANDE, Espacio.motivoHabitable(1.013, 2.1, 5596.0));
        // TRAPPIST-1 e
        assertEquals(MotivoHabitable.PODRIA_SERLO, Espacio.motivoHabitable(0.646, 0.92, 2566.0));
    }

    @Test
    void sinElDatoQueDecideElMotivoDiceCualFalta() {
        assertEquals(MotivoHabitable.SIN_ENERGIA, Espacio.motivoHabitable(null, 0.92, SOL));
        assertEquals(MotivoHabitable.SIN_TEMPERATURA_DE_LA_ESTRELLA, Espacio.motivoHabitable(0.646, 0.92, null));
        assertEquals(MotivoHabitable.SIN_RADIO, Espacio.motivoHabitable(0.646, null, 2566.0));
        // fuera de la zona, el radio ya no importa
        assertEquals(MotivoHabitable.DEMASIADA_ENERGIA, Espacio.motivoHabitable(4.15, null, SOL));
    }

    // habitable y el motivo no se pueden contradecir: habitable sale del motivo
    @Test
    void habitableEsLoQueDiceSuMotivo() {
        assertTrue(MotivoHabitable.PODRIA_SERLO.habitable());
        assertFalse(MotivoHabitable.DEMASIADA_ENERGIA.habitable());
        assertFalse(MotivoHabitable.DEMASIADO_POCA_ENERGIA.habitable());
        assertFalse(MotivoHabitable.DEMASIADO_GRANDE.habitable());
        assertNull(MotivoHabitable.SIN_ENERGIA.habitable());
        assertNull(MotivoHabitable.SIN_TEMPERATURA_DE_LA_ESTRELLA.habitable());
        assertNull(MotivoHabitable.SIN_RADIO.habitable());
    }

    @Test
    void habitableSoloSiEstaEnLaZonaYEsRocoso() {
        // TRAPPIST-1 e
        assertTrue(Espacio.habitable(0.646, 0.92, 2566.0));
        // en la zona, pero subneptuno: sin superficie sólida
        assertFalse(Espacio.habitable(1.0, 2.4, SOL));
        // rocoso, pero recibe demasiada energía
        assertFalse(Espacio.habitable(4.15, 1.12, SOL));
    }

    @Test
    void habitableEsDesconocidoSoloSiFaltaElDatoQueDecide() {
        assertNull(Espacio.habitable(null, 0.92, SOL));
        assertNull(Espacio.habitable(0.646, 0.92, null));
        assertNull(Espacio.habitable(0.646, null, 2566.0));
        // fuera de la zona ya no es habitable, aunque no se sepa el radio
        assertFalse(Espacio.habitable(4.15, null, SOL));
    }
}
