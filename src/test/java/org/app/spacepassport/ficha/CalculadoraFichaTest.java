package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.sistemasolar.PlanetaSolar;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Datos reales de NASA Exoplanet Archive (tabla pscomppars)
class CalculadoraFichaTest {

    private final CalculadoraFicha calculadora = new CalculadoraFicha(ModeloMasaRadio.desdeDatosNasa());
    private final DatosViajero viajera = DatosViajero.desdeEdad(20, 60.0);

    private final Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.42988881);
    private final Planeta trappist1e =
            new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit", trappist1);

    private final Estrella peg51 = new Estrella("51 Peg", 5761.0, 15.4614);
    private final Planeta peg51b =
            new Planeta("51 Peg b", 14.1, 193.87532827, 4.2307966, 506.1775, 1995, "Radial Velocity", peg51);

    @Test
    void edadEnTrappist1e() {
        assertEquals(1197.34, calculadora.calcular(trappist1e, viajera).edadEnElPlaneta(), 0.01);
    }

    @Test
    void gravedadYPesoEnTrappist1e() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(0.8176, ficha.gravedad(), 0.0001);
        assertEquals(49.05, ficha.pesoEnElPlaneta(), 0.01);
    }

    @Test
    void distanciaYViajeHastaTrappist1e() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(40.54, ficha.distanciaAniosLuz(), 0.01);
        assertEquals(714_931, ficha.viajeEnAnios(), 50);
    }

    @Test
    void trappist1eEsRocosoYHabitable() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(TipoPlaneta.ROCOSO, ficha.tipo());
        assertTrue(ficha.enZonaHabitable());
        assertTrue(ficha.habitable());
    }

    @Test
    void peg51bEsGiganteGaseosoYNoHabitable() {
        Ficha ficha = calculadora.calcular(peg51b, viajera);

        assertEquals(TipoPlaneta.GIGANTE_GASEOSO, ficha.tipo());
        assertFalse(ficha.enZonaHabitable());
        assertFalse(ficha.habitable());
    }

    @Test
    void unGiganteGaseosoEnLaZonaHabitableNoEsHabitable() {
        // HD 20782 b: recibe 0,69 veces la energía de la Tierra, pero mide 13,6 radios terrestres
        Planeta hd20782b = new Planeta("HD 20782 b", 13.6, 472.83, 597.0643, 0.6863, 2006, "Radial Velocity",
                new Estrella("HD 20782", 5782.13, 35.9864));

        Ficha ficha = calculadora.calcular(hd20782b, viajera);

        assertTrue(ficha.enZonaHabitable());
        assertFalse(ficha.habitable());
    }

    @Test
    void enLaZonaHabitableSinRadioNoSeSabeSiEsHabitable() {
        Planeta sinRadio = new Planeta("Sin radio", null, 0.692, 6.101013, 0.646, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(sinRadio, viajera);

        assertTrue(ficha.enZonaHabitable());
        assertNull(ficha.habitable());
    }

    @Test
    void conMasaYRadioMedidosElPesoNoEsEstimado() {
        trappist1e.setMasaEstimada(false);
        trappist1e.setRadioEstimado(false);

        assertFalse(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void conLaMasaEstimadaElPesoEsEstimado() {
        trappist1e.setMasaEstimada(true);
        trappist1e.setRadioEstimado(false);

        assertTrue(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void conElRadioEstimadoElPesoEsEstimadoAunqueNoSeSepaLaMasa() {
        trappist1e.setRadioEstimado(true);

        assertTrue(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void sinSaberDeDondeSalenMasaYRadioNoSeSabeSiElPesoEsEstimado() {
        trappist1e.setMasaEstimada(false);

        assertNull(calculadora.calcular(trappist1e, viajera).pesoEstimado());
    }

    @Test
    void conMasaYRadioMedidosNoHayMargen() {
        Ficha ficha;

        trappist1e.setMasaEstimada(false);
        trappist1e.setRadioEstimado(false);

        ficha = calculadora.calcular(trappist1e, viajera);

        assertNull(ficha.pesoMinimo());
        assertNull(ficha.pesoMaximo());
    }

    @Test
    void conElPesoEstimadoHayMargenAlrededorDelPesoDeLaNasa() {
        // Kepler-257 d: la NASA saca su masa (21,7 Tierras) del radio (4,95), "M-R relationship"
        Planeta kepler257d = new Planeta("Kepler-257 d", 4.95, 21.7, 24.664551, 15.2, 2014, "Transit",
                new Estrella("Kepler-257", 5180.0, null));
        Ficha ficha;

        masaSacadaDelRadio(kepler257d);

        ficha = calculadora.calcular(kepler257d, viajera);

        // tipo Neptuno: ×/÷ 2,00
        assertEquals(53.14, ficha.pesoEnElPlaneta(), 0.01);
        assertEquals(26.60, ficha.pesoMinimo(), 0.01);
        assertEquals(106.15, ficha.pesoMaximo(), 0.01);
    }

    @Test
    void elMargenEsElMismoFactorHaciaArribaQueHaciaAbajo() {
        Ficha ficha;

        masaSacadaDelRadio(trappist1e);

        ficha = calculadora.calcular(trappist1e, viajera);

        // 33,1 kg y 72,6 kg: en kilos parece torcido, pero son 49 kg ÷ 1,48 y 49 kg × 1,48
        assertEquals(ficha.pesoEnElPlaneta() / ficha.pesoMinimo(),
                ficha.pesoMaximo() / ficha.pesoEnElPlaneta(), 1e-9);
    }

    @Test
    void conUnaMasaMaximaNoHayMargen() {
        Ficha ficha;

        // Kepler-22 b: la NASA solo dice que su masa es como mucho 9,1 Tierras (pl_bmasselim = 1)
        masaSacadaDelRadio(trappist1e);
        trappist1e.setMasaMaxima(true);

        ficha = calculadora.calcular(trappist1e, viajera);

        assertTrue(ficha.pesoEstimado());
        assertNull(ficha.pesoMinimo());
    }

    @Test
    void unGiganteTieneSuPropioMargen() {
        // Kepler-693 b: 10,18 radios y 73,8 Tierras sacadas del radio; gigante: ×/÷ 2,99
        Planeta kepler693b = new Planeta("Kepler-693 b", 10.18, 73.8, 15.37, 30.0, 2016, "Transit",
                new Estrella("Kepler-693", 4600.0, null));
        Ficha ficha;

        masaSacadaDelRadio(kepler693b);

        ficha = calculadora.calcular(kepler693b, viajera);

        assertEquals(TipoPlaneta.GIGANTE_GASEOSO, ficha.tipo());
        assertEquals(14.29, ficha.pesoMinimo(), 0.01);
        assertEquals(127.74, ficha.pesoMaximo(), 0.01);
    }

    @Test
    void conElRadioEstimadoNoHayMargenPorqueElModeloAprendioLaMasaDesdeElRadio() {
        Ficha ficha;

        // 51 Peg b: la NASA calcula el radio a partir de la masa. Su masa es medida, pero aunque fuese
        // estimada no habría margen: lo que lo impide es el radio
        peg51b.setMasaEstimada(true);
        peg51b.setRadioEstimado(true);

        ficha = calculadora.calcular(peg51b, viajera);

        assertTrue(ficha.pesoEstimado());
        assertNull(ficha.pesoMinimo());
        assertNull(ficha.pesoMaximo());
    }

    @Test
    void conUnaMasaMinimaNoHayMargenAunqueElRadioSeaMedido() {
        Ficha ficha;

        // Como K2-266 c: radio medido (Rodriguez et al. 2018) y masa "Msin(i)/sin(i)", que no sale del radio
        trappist1e.setMasaEstimada(true);
        trappist1e.setMasaMinima(true);
        trappist1e.setRadioEstimado(false);

        ficha = calculadora.calcular(trappist1e, viajera);

        assertTrue(ficha.pesoEstimado());
        assertNull(ficha.pesoMinimo());
        assertNull(ficha.pesoMaximo());
    }

    @Test
    void sinSaberSiLaMasaEsUnLimiteNoHayMargen() {
        trappist1e.setMasaEstimada(true);
        trappist1e.setRadioEstimado(false);

        assertNull(calculadora.calcular(trappist1e, viajera).pesoMinimo());
    }

    @Test
    void alrededorDeUnaEnanaRojaLaZonaHabitableRecibeMenosEnergia() {
        // Con lo que recibe la Tierra, alrededor de TRAPPIST-1 (2.566 K) ya está fuera: demasiado cerca
        Planeta comoLaTierra = new Planeta("Como la Tierra", 1.0, 1.0, 6.1, 1.0, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(comoLaTierra, viajera);

        assertFalse(ficha.enZonaHabitable());
        assertFalse(ficha.habitable());
    }

    @Test
    void enMarteLaFichaUsaLaGravedadMedidaYUnaMisionReal() {
        Ficha ficha = calculadora.calcular(delSistemaSolar("Marte"), viajera);
        DatosSistemaSolar solar;

        // 60 kg × 0,377
        assertEquals(22.62, ficha.pesoEnElPlaneta(), 0.01);
        assertFalse(ficha.pesoEstimado());
        assertNull(ficha.pesoMinimo());
        assertEquals(TipoPlaneta.ROCOSO, ficha.tipo());
        // sin años luz ni Voyager en línea recta
        assertNull(ficha.distanciaAniosLuz());
        assertNull(ficha.viajeEnAnios());
        solar = ficha.sistemaSolar();
        // 54,6 millones de km a la velocidad de la luz
        assertEquals(3.04, solar.distanciaMinimaMinutosLuz(), 0.01);
        assertEquals(22.32, solar.distanciaMaximaMinutosLuz(), 0.01);
        assertEquals(203, solar.diasDeViaje());
        assertEquals("el róver Perseverance", solar.mision());
    }

    // Está en la zona habitable (recibe 0,43) y es rocoso: la regla dice "podría"; la nota dice lo que se sabe
    @Test
    void marteCumpleLaReglaDeHabitableYLlevaSuNota() {
        Ficha ficha = calculadora.calcular(delSistemaSolar("Marte"), viajera);

        assertTrue(ficha.habitable());
        assertFalse(ficha.sistemaSolar().habitado());
        assertTrue(ficha.sistemaSolar().notaHabitable().contains("160 veces menos presión"));
    }

    @Test
    void laTierraEstaHabitadaYEnEllaPesasLoMismo() {
        Ficha ficha = calculadora.calcular(delSistemaSolar("Tierra"), viajera);

        assertEquals(60.0, ficha.pesoEnElPlaneta(), 1e-9);
        assertEquals(20.0, ficha.edadEnElPlaneta(), 0.01);
        assertTrue(ficha.habitable());
        assertTrue(ficha.sistemaSolar().habitado());
        assertTrue(ficha.sistemaSolar().esLaTierra());
        assertNull(ficha.sistemaSolar().diasDeViaje());
    }

    // Con masa / radio² saldrían 64 kg; la NASA mide 0,916 contando el giro
    @Test
    void enSaturnoPesasLoQueDiceLaGravedadMedida() {
        Ficha ficha = calculadora.calcular(delSistemaSolar("Saturno"), viajera);

        assertEquals(54.96, ficha.pesoEnElPlaneta(), 0.01);
        assertEquals(TipoPlaneta.GIGANTE_GASEOSO, ficha.tipo());
        assertFalse(ficha.habitable());
    }

    @Test
    void neptunoEsTipoNeptuno() {
        assertEquals(TipoPlaneta.TIPO_NEPTUNO, calculadora.calcular(delSistemaSolar("Neptuno"), viajera).tipo());
    }

    @Test
    void laFichaDicePorQueNoEsHabitableYDondeEstaSuZona() {
        // 51 Peg b: recibe 506 veces la energía de la Tierra alrededor de una estrella de 5.761 K
        Ficha ficha = calculadora.calcular(peg51b, viajera);

        assertFalse(ficha.habitable());
        assertEquals(MotivoHabitable.DEMASIADA_ENERGIA, ficha.motivoHabitable());
        assertEquals(1.104, ficha.zonaHabitable().hasta(), 0.001);
    }

    @Test
    void enLaFichaElMotivoYHabitableCoinciden() {
        Ficha ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(MotivoHabitable.PODRIA_SERLO, ficha.motivoHabitable());
        assertTrue(ficha.habitable());
    }

    @Test
    void unExoplanetaNoTieneDatosDelSistemaSolar() {
        assertNull(calculadora.calcular(trappist1e, viajera).sistemaSolar());
    }

    private static Planeta delSistemaSolar(String nombre) {
        PlanetaSolar solar = SistemaSolar.PLANETAS.stream()
                .filter(planeta -> planeta.nombre().equals(nombre))
                .findFirst()
                .orElseThrow();
        return SistemaSolar.nuevoPlaneta(solar, SistemaSolar.sol());
    }

    // La masa sale de un radio medido: ni mínimo ni límite
    private static void masaSacadaDelRadio(Planeta planeta) {
        planeta.setMasaEstimada(true);
        planeta.setMasaMinima(false);
        planeta.setMasaMaxima(false);
        planeta.setRadioEstimado(false);
    }

    @Test
    void sinSaberDeDondeSaleElRadioNoHayMargen() {
        trappist1e.setMasaEstimada(true);

        assertNull(calculadora.calcular(trappist1e, viajera).pesoMinimo());
    }

    @Test
    void sinPesoNoHayMargenAunqueSeaEstimado() {
        Planeta sinMasa = new Planeta("Sin masa", 0.92, null, 6.101013, 0.646, 2017, "Transit", trappist1);
        Ficha ficha;

        sinMasa.setMasaEstimada(true);

        ficha = calculadora.calcular(sinMasa, viajera);

        assertNull(ficha.pesoMinimo());
        assertNull(ficha.pesoMaximo());
    }

    @Test
    void sinMasaNoHayGravedadNiPesoPeroSiEdad() {
        Planeta sinMasa = new Planeta("Sin masa", 0.92, null, 6.101013, 0.646, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(sinMasa, viajera);

        assertNull(ficha.gravedad());
        assertNull(ficha.pesoEnElPlaneta());
        assertEquals(1197.34, ficha.edadEnElPlaneta(), 0.01);
    }

    @Test
    void sinDistanciaDeLaEstrellaNoHayDistanciaNiViaje() {
        Estrella sinDistancia = new Estrella("Sin distancia", 2566.0, null);
        Planeta planeta = new Planeta("Planeta", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit", sinDistancia);

        Ficha ficha = calculadora.calcular(planeta, viajera);

        assertNull(ficha.distanciaAniosLuz());
        assertNull(ficha.viajeEnAnios());
    }

    @Test
    void sinEnergiaRecibidaNoSeSabeSiEsHabitable() {
        Planeta planeta = new Planeta("Planeta", 0.92, 0.692, 6.101013, null, 2017, "Transit", trappist1);

        Ficha ficha = calculadora.calcular(planeta, viajera);

        assertNull(ficha.enZonaHabitable());
        assertNull(ficha.habitable());
        assertEquals(MotivoHabitable.SIN_ENERGIA, ficha.motivoHabitable());
        assertEquals(Espacio.zonaHabitable(trappist1.getTemperatura()), ficha.zonaHabitable());
    }

    @Test
    void elBordeDeLaZonaHabitableSeIncluyeEnLaFicha() {
        ZonaHabitable zona = Espacio.zonaHabitable(trappist1.getTemperatura());
        Ficha ficha;

        trappist1e.setEnergiaRecibida(zona.hasta());

        ficha = calculadora.calcular(trappist1e, viajera);

        assertEquals(zona, ficha.zonaHabitable());
        assertTrue(ficha.enZonaHabitable());
        assertEquals(MotivoHabitable.PODRIA_SERLO, ficha.motivoHabitable());
    }
}
