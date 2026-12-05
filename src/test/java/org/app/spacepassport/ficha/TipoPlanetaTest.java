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
            "3.99, SUBNEPTUNO",
            "4.0, TIPO_NEPTUNO",
            "9.99, TIPO_NEPTUNO",
            "10.0, GIGANTE_GASEOSO",
            "14.1, GIGANTE_GASEOSO"
    })
    void clasificaSegunElRadio(double radio, TipoPlaneta esperado) {
        assertEquals(esperado, TipoPlaneta.segunRadio(radio));
    }

    @Test
    void sinRadioNoHayTipo() {
        assertNull(TipoPlaneta.segunRadio(null));
    }
}
