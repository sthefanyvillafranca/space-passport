package org.app.spacepassport.ficha;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
