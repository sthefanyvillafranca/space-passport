package org.app.spacepassport.prediccion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegresionLinealTest {

    @Test
    void puntosSobreUnaRectaDevuelvenEsaRectaSinDispersion() {
        // y = 1 + 2x
        RegresionLineal recta = RegresionLineal.ajustar(new double[] {0, 1, 2, 3}, new double[] {1, 3, 5, 7});

        assertEquals(1.0, recta.a(), 1e-12);
        assertEquals(2.0, recta.b(), 1e-12);
        assertEquals(0.0, recta.sigma(), 1e-12);
        assertEquals(21.0, recta.predecir(10), 1e-12);
    }

    @Test
    void conRuidoLaRectaPasaPorElMedioYSigmaMideCuantoSeAparta() {
        // Dos puntos 1 por encima y dos 1 por debajo de y = x: restos 1, -1, -1, 1
        RegresionLineal recta = RegresionLineal.ajustar(new double[] {0, 0, 2, 2}, new double[] {1, -1, 1, 3});

        assertEquals(0.0, recta.a(), 1e-12);
        assertEquals(1.0, recta.b(), 1e-12);
        // raíz de (1 + 1 + 1 + 1) / (4 - 2)
        assertEquals(Math.sqrt(2), recta.sigma(), 1e-12);
    }

    @Test
    void conMenosDeTresPuntosNoSeAjusta() {
        assertThrows(IllegalArgumentException.class,
                () -> RegresionLineal.ajustar(new double[] {0, 1}, new double[] {0, 1}));
    }

    @Test
    void conTodasLasXIgualesNoHayRecta() {
        assertThrows(IllegalArgumentException.class,
                () -> RegresionLineal.ajustar(new double[] {2, 2, 2}, new double[] {1, 2, 3}));
    }

    @Test
    void xEYDeDistintoTamanioNoSeAjustan() {
        assertThrows(IllegalArgumentException.class,
                () -> RegresionLineal.ajustar(new double[] {0, 1, 2}, new double[] {0, 1}));
    }
}
