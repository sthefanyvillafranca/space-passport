package org.app.spacepassport.ficha;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TipoPlanetaTest {

    @ParameterizedTest
    @CsvSource({
            "0.92, ROCOSO",
            "1.59, ROCOSO",
            "1.6, SUBNEPTUNO",
            "3.49, SUBNEPTUNO",
            "3.5, TIPO_NEPTUNO",
            "5.99, TIPO_NEPTUNO",
            "6.0, GIGANTE_GASEOSO",
            "14.1, GIGANTE_GASEOSO"
    })
    void clasificaSegunElRadio(double radio, TipoPlaneta esperado) {
        assertEquals(esperado, TipoPlaneta.segunRadio(radio));
    }

    // Radios ecuatoriales de la NASA (Planetary Fact Sheet), en radios terrestres
    @ParameterizedTest
    @CsvSource({
            "Marte, 0.532, ROCOSO",
            "Neptuno, 3.88, TIPO_NEPTUNO",
            "Urano, 4.01, TIPO_NEPTUNO",
            "Saturno, 9.45, GIGANTE_GASEOSO",
            "Júpiter, 11.21, GIGANTE_GASEOSO"
    })
    void losPlanetasDelSistemaSolarSalenDeSuTipo(String planeta, double radio, TipoPlaneta esperado) {
        assertEquals(esperado, TipoPlaneta.segunRadio(radio), planeta);
    }

    @Test
    void sinRadioNoHayTipo() {
        assertNull(TipoPlaneta.segunRadio(null));
    }
}
