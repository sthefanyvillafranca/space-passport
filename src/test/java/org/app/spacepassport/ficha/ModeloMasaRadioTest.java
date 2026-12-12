package org.app.spacepassport.ficha;

import org.app.spacepassport.prediccion.RegresionLineal;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModeloMasaRadioTest {

    // datos/planetas-medidos.csv: 1.305 planetas de pscomppars con pl_bmassprov = "Mass", el radio medido, sin
    // límites y con masa y radio al menos a 3 sigma (12 dic 2026)
    private final ModeloMasaRadio conDatosNasa = ModeloMasaRadio.desdeDatosNasa();

    @Test
    void conLosDatosDeLaNasaCadaTipoTieneSuMargen() {
        assertEquals(1.48, conDatosNasa.factorMargen(TipoPlaneta.ROCOSO), 0.01);
        assertEquals(1.66, conDatosNasa.factorMargen(TipoPlaneta.SUBNEPTUNO), 0.01);
        assertEquals(2.00, conDatosNasa.factorMargen(TipoPlaneta.TIPO_NEPTUNO), 0.01);
        assertEquals(2.99, conDatosNasa.factorMargen(TipoPlaneta.GIGANTE_GASEOSO), 0.01);
    }

    @Test
    void sinTipoNoHayMargen() {
        assertNull(conDatosNasa.factorMargen(null));
    }

    @Test
    void aprendeLaLeyDePotenciaDeUnosPlanetasInventados() {
        // M = 2 · R^3 exacta: en log10, a = log10(2) y b = 3, sin dispersión, así que el factor es 1
        ModeloMasaRadio modelo = ModeloMasaRadio.entrenar(List.of(
                new PlanetaMedido("a", 1.1, 2 * Math.pow(1.1, 3)),
                new PlanetaMedido("b", 1.3, 2 * Math.pow(1.3, 3)),
                new PlanetaMedido("c", 1.5, 2 * Math.pow(1.5, 3))));

        RegresionLineal recta = modelo.recta(TipoPlaneta.ROCOSO);
        assertEquals(Math.log10(2), recta.a(), 1e-12);
        assertEquals(3.0, recta.b(), 1e-12);
        assertEquals(1.0, modelo.factorMargen(TipoPlaneta.ROCOSO), 1e-12);
    }

    @Test
    void unTipoSinPlanetasParaAprenderNoTieneMargen() {
        ModeloMasaRadio soloRocosos = ModeloMasaRadio.entrenar(List.of(
                new PlanetaMedido("a", 1.1, 1.0),
                new PlanetaMedido("b", 1.3, 2.0),
                new PlanetaMedido("c", 1.5, 3.0)));

        assertNull(soloRocosos.factorMargen(TipoPlaneta.GIGANTE_GASEOSO));
    }

    @Test
    void unaMasaOUnRadioSinLogaritmoSeRechazan() {
        assertThrows(IllegalArgumentException.class, () -> new PlanetaMedido("sin masa", 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new PlanetaMedido("radio negativo", -1.0, 1.0));
    }
}
