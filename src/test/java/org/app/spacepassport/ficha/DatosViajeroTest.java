package org.app.spacepassport.ficha;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatosViajeroTest {

    @Test
    void veinteAniosSonVeinteVecesTrescientosSesentaYCincoDiasYCuarto() {
        assertEquals(7305.0, DatosViajero.desdeEdad(20, 60.0).diasVividos());
    }

    // De 2006 a 2026 hay cinco años bisiestos: 20 × 365 + 5 = 7305 días
    @Test
    void desdeFechaNacimientoCuentaLosDiasExactos() {
        DatosViajero viajero = DatosViajero.desdeFechaNacimiento(
                LocalDate.of(2006, 1, 1), LocalDate.of(2026, 1, 1), 60.0);

        assertEquals(7305.0, viajero.diasVividos());
    }

    @Test
    void pesoCeroNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> DatosViajero.desdeEdad(20, 0));
    }

    @Test
    void diasNegativosNoSePermiten() {
        assertThrows(IllegalArgumentException.class, () -> new DatosViajero(-1, 60.0));
    }
}
