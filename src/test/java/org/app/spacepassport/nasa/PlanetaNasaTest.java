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

    // Msin(i)/sin(i) cuenta como mínimo: casi siempre la inclinación no está medida y sale el mismo número
    @ParameterizedTest
    @ValueSource(strings = {"Msini", "Msin(i)/sin(i)"})
    void unaMasaMinimaEsMinima(String procedenciaMasa) {
        assertTrue(conProcedencia(procedenciaMasa, RADIO_DE_UN_ARTICULO).masaMinima());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Mass", "M-R relationship"})
    void unaMasaMedidaODeducidaDelRadioNoEsMinima(String procedenciaMasa) {
        assertFalse(conProcedencia(procedenciaMasa, RADIO_DE_UN_ARTICULO).masaMinima());
    }

    // Kepler-22 b: "Mass", pero pl_bmasselim = 1, como mucho 9,1 Tierras
    @Test
    void unLimiteSuperiorEsUnaMasaMaximaYNoUnaMedida() {
        PlanetaNasa kepler22b = conLimites("Mass", 1, RADIO_DE_UN_ARTICULO, 0);

        assertTrue(kepler22b.masaEstimada());
        assertTrue(kepler22b.masaMaxima());
        assertFalse(kepler22b.masaMinima());
    }

    // HD 219134 d: "Mass" con pl_bmasselim = -1
    @Test
    void unLimiteInferiorEsUnaMasaMinima() {
        PlanetaNasa planeta = conLimites("Mass", -1, RADIO_DE_UN_ARTICULO, 0);

        assertTrue(planeta.masaEstimada());
        assertTrue(planeta.masaMinima());
        assertFalse(planeta.masaMaxima());
    }

    // Kepler-129 b: un Msini que además es límite superior; gana el máximo
    @Test
    void unMinimoQueEsLimiteSuperiorCuentaComoMaximo() {
        PlanetaNasa kepler129b = conLimites("Msini", 1, RADIO_DE_UN_ARTICULO, 0);

        assertTrue(kepler129b.masaMaxima());
        assertFalse(kepler129b.masaMinima());
    }

    @Test
    void sinLimitesUnaMasaMedidaNoEsMinimaNiMaxima() {
        PlanetaNasa trappist1e = conLimites("Mass", 0, RADIO_DE_UN_ARTICULO, 0);

        assertFalse(trappist1e.masaEstimada());
        assertFalse(trappist1e.masaMinima());
        assertFalse(trappist1e.masaMaxima());
    }

    // TOI-2796 b: el radio es como poco 17,3 veces el de la Tierra (pl_radelim = -1)
    @Test
    void unRadioConLimiteInferiorEsUnRadioMinimoYNoUnaMedida() {
        PlanetaNasa toi2796b = conLimites("Mass", 0, RADIO_DE_UN_ARTICULO, -1);

        assertTrue(toi2796b.radioEstimado());
        assertTrue(toi2796b.radioMinimo());
        assertFalse(toi2796b.masaEstimada());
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
        assertNull(planeta.masaMinima());
        assertNull(planeta.masaMaxima());
        assertNull(planeta.radioEstimado());
        assertNull(planeta.radioMinimo());
    }

    private static PlanetaNasa conProcedencia(String procedenciaMasa, String referenciaRadio) {
        return new PlanetaNasa("Planeta", "Estrella", null, null, null, null, null, null, null, null, 2017, null, null,
                procedenciaMasa, referenciaRadio);
    }

    private static PlanetaNasa conLimites(String procedenciaMasa, Integer limiteMasa, String referenciaRadio,
                                          Integer limiteRadio) {
        return new PlanetaNasa("Planeta", "Estrella", null, null, null, null, null, null, null, null, 2017, null, null,
                procedenciaMasa, referenciaRadio, limiteMasa, limiteRadio);
    }
}
