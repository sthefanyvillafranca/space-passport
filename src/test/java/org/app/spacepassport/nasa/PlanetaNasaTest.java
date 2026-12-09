package org.app.spacepassport.nasa;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Textos reales de pl_bmassprov y pl_rade_reflink en la tabla pscomppars
class PlanetaNasaTest {

    private static final String RADIO_CALCULADO =
            "<a refstr=CALCULATED_VALUE href=/docs/pscp_calc.html target=_blank>Calculated Value</a>";
    // TRAPPIST-1 e
    private static final String RADIO_DE_UN_ARTICULO = "<a refstr=AGOL_ET_AL__2021"
            + " href=https://ui.adsabs.harvard.edu/abs/2021PSJ.....2....1A/abstract target=ref>Agol et al. 2021</a>";

    @Test
    void unaMasaMedidaNoEsEstimada() {
        assertFalse(conProcedencia("Mass", RADIO_DE_UN_ARTICULO).masaEstimada());
    }

    // Msini es la masa mínima; M-R relationship la deduce del radio
    @ParameterizedTest
    @ValueSource(strings = {"Msini", "Msin(i)/sin(i)", "M-R relationship"})
    void unaMasaMinimaODeducidaEsEstimada(String procedenciaMasa) {
        assertTrue(conProcedencia(procedenciaMasa, RADIO_DE_UN_ARTICULO).masaEstimada());
    }

    @Test
    void unRadioCalculadoPorLaNasaEsEstimado() {
        assertTrue(conProcedencia("Mass", RADIO_CALCULADO).radioEstimado());
    }

    @Test
    void unRadioDeUnArticuloNoEsEstimado() {
        assertFalse(conProcedencia("Mass", RADIO_DE_UN_ARTICULO).radioEstimado());
    }

    @Test
    void sinProcedenciaNoSeSabe() {
        PlanetaNasa planeta = conProcedencia(null, null);

        assertNull(planeta.masaEstimada());
        assertNull(planeta.radioEstimado());
    }

    private static PlanetaNasa conProcedencia(String procedenciaMasa, String referenciaRadio) {
        return new PlanetaNasa("Planeta", "Estrella", null, null, null, null, null, null, null, null, 2017, null, null,
                procedenciaMasa, referenciaRadio);
    }
}
