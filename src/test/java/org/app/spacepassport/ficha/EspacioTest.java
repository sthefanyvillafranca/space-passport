package org.app.spacepassport.ficha;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EspacioTest {

    // Los dos límites cuentan como dentro de la zona
    @ParameterizedTest
    @ValueSource(doubles = {0.35, 0.646, 1.0, 1.1})
    void dentroDeLaZonaHabitable(double energiaRecibida) {
        assertTrue(Espacio.enZonaHabitable(energiaRecibida));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.349, 1.101, 506.1775})
    void fueraDeLaZonaHabitable(double energiaRecibida) {
        assertFalse(Espacio.enZonaHabitable(energiaRecibida));
    }

    @Test
    void habitableSoloSiEstaEnLaZonaYEsRocoso() {
        assertTrue(Espacio.habitable(0.646, 0.92));
        // en la zona, pero subneptuno: sin superficie sólida
        assertFalse(Espacio.habitable(1.0, 2.4));
        // rocoso, pero recibe demasiada energía
        assertFalse(Espacio.habitable(4.15, 1.12));
    }

    @Test
    void habitableEsDesconocidoSoloSiFaltaElDatoQueDecide() {
        assertNull(Espacio.habitable(null, 0.92));
        assertNull(Espacio.habitable(0.646, null));
        // fuera de la zona ya no es habitable, aunque no se sepa el radio
        assertFalse(Espacio.habitable(4.15, null));
    }
}
