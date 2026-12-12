package org.app.spacepassport.nasa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// Valores de referencia calculados aparte con Python
class CuriosidadesTest {

    @Test
    void laZonaHabitableGanaATodoLoDemas() {
        // TRAPPIST-1 e: también está cerca (40,5 años luz), pero lo habitable es más llamativo
        PlanetaNasa trappist1e = alrededorDe(2566.0, 0.92, 6.101013, 0.646, 12.42988881);

        assertEquals("Está en la zona habitable: recibe 0,65 veces la energía que llega a la Tierra",
                Curiosidades.de(trappist1e));
    }

    // La zona habitable depende de la estrella: 0,3 veces la energía de la Tierra está dentro alrededor de una
    // enana roja de 2.600 K, pero fuera alrededor de una estrella como el Sol
    @Test
    void laZonaHabitableDependeDeLaEstrella() {
        assertEquals("Está en la zona habitable: recibe 0,30 veces la energía que llega a la Tierra",
                Curiosidades.de(alrededorDe(2600.0, 1.0, 50.0, 0.3, 100.0)));
        assertEquals("Su año dura 50,0 días terrestres", Curiosidades.de(alrededorDe(5780.0, 1.0, 50.0, 0.3, 100.0)));
    }

    @Test
    void sinLaTemperaturaDeLaEstrellaNoSeSabeSiEstaEnLaZonaHabitable() {
        assertEquals("Su año dura 50,0 días terrestres", Curiosidades.de(planeta(1.0, 50.0, 1.0, 100.0, "Transit")));
    }

    @Test
    void unAnioDeMenosDeUnDiaSeCuentaEnHoras() {
        assertEquals("Su año dura solo 18 horas", Curiosidades.de(planeta(1.9, 0.75, 2000.0, 12.6, "Transit")));
    }

    @Test
    void aMenosDeVeinteAniosLuzEsCercano() {
        assertEquals("Está a solo 9,8 años luz de la Tierra", Curiosidades.de(planeta(1.2, 30.0, 3.0, 3.0, "Transit")));
    }

    @Test
    void masDeCienVecesLaEnergiaDeLaTierraEsAbrasador() {
        // HD 189733 b: también es gigante, pero recibir 356 veces la energía es más llamativo
        PlanetaNasa hd189733b = planeta(12.66617, 2.21857567, 356.0, 19.7638, "Transit");

        assertEquals("Un mundo abrasador: recibe 356 veces la energía que llega a la Tierra", Curiosidades.de(hd189733b));
    }

    @Test
    void unAnioDeMasDeDosAniosSeCuentaEnAniosTerrestres() {
        assertEquals("Su año dura 11,0 años terrestres", Curiosidades.de(planeta(2.0, 4000.0, 0.01, 100.0, "Transit")));
    }

    @Test
    void unAnioLargoGanaAQueSeaGigante() {
        // GJ 849 b: 13,9 veces el radio de la Tierra y un año de 1.924 días
        assertEquals("Su año dura 5,3 años terrestres", Curiosidades.de(planeta(13.9, 1924.0, 0.05, 8.8, "Radial Velocity")));
    }

    @Test
    void masDeDiezVecesElRadioDeLaTierraEsGigante() {
        assertEquals("Es 12,0 veces más ancho que la Tierra", Curiosidades.de(planeta(12.0, 400.0, 5.0, 100.0, "Transit")));
    }

    @Test
    void serFotografiadoDirectamenteGanaAQueSeaGigante() {
        // AB Pic b: también mide 12,3 radios terrestres, pero casi todos los fotografiados son gigantes
        PlanetaNasa abPicB = planeta(12.3, null, 0.0, 50.0475, "Imaging");

        assertEquals("Uno de los pocos planetas fotografiados directamente", Curiosidades.de(abPicB));
    }

    @Test
    void sinNadaLlamativoCuentaCuantoDuraSuAnio() {
        assertEquals("Su año dura 50,0 días terrestres", Curiosidades.de(planeta(2.0, 50.0, 5.0, 100.0, "Transit")));
    }

    @Test
    void soloConLaDistanciaCuentaCuantoTardariaLaVoyager() {
        assertEquals("La Voyager 1 tardaría 5.751.712 años en llegar",
                Curiosidades.de(planeta(null, null, null, 100.0, "Transit")));
    }

    @Test
    void sinNingunDatoNoHayCuriosidad() {
        assertNull(Curiosidades.de(planeta(null, null, null, null, null)));
    }

    private static PlanetaNasa planeta(Double radio, Double periodo, Double energia, Double distancia, String metodo) {
        return new PlanetaNasa("Planeta", "Estrella", radio, null, periodo, energia, null, distancia, null, null, 2006,
                null, metodo, null, null);
    }

    private static PlanetaNasa alrededorDe(Double temperaturaEstrella, Double radio, Double periodo, Double energia,
                                           Double distancia) {
        return new PlanetaNasa("Planeta", "Estrella", radio, null, periodo, energia, temperaturaEstrella, distancia,
                null, null, 2017, null, "Transit", null, null);
    }
}
