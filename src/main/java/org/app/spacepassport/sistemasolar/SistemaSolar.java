package org.app.spacepassport.sistemasolar;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Los ocho planetas del sistema solar con datos de la NASA. No están en NASA Exoplanet Archive (no son exoplanetas),
// así que se cargan al arrancar (DatosIniciales) y la ficha usa lo que aquí sí se sabe: la gravedad medida,
// la distancia a la Tierra y el viaje de una misión real.
// Fuentes, consultadas el 12 de diciembre de 2026:
// - Masa, radio ecuatorial, gravedad y periodo: Planetary Fact Sheet, tabla en proporción a la Tierra
//   (https://nssdc.gsfc.nasa.gov/planetary/factsheet/planet_table_ratio.html). Su nota: la gravedad es "at the
//   equator", contando el giro, y en los gigantes "at the 1 bar pressure level in the atmosphere"
// - Semieje mayor y distancia mínima y máxima a la Tierra: la ficha de cada planeta (marsfact.html y demás)
// - Descubrimiento: las fichas ("Discovery Date: Prehistoric") y science.nasa.gov/uranus/facts y /neptune/facts
//   ("Neptune is the only planet in our solar system not visible to the naked eye")
// - Misiones: science.nasa.gov/mission/messenger, /magellan, /mars-2020-perseverance, /voyager/voyager-1 y /voyager-2
// - Sol: Sun Fact Sheet, "Effective temperature: 5772 K"
public final class SistemaSolar {

    public static final String NOMBRE_DEL_SOL = "Sol";
    // Como en Parada.TIERRA: los planetas del Sol están en el mismo sistema que la Tierra
    public static final String NOMBRE_DEL_SISTEMA = "Sistema solar";
    public static final double TEMPERATURA_DEL_SOL = 5772;

    private static final String PREHISTORIA = "a simple vista, desde la prehistoria";
    private static final Mision VOYAGER_1_A_JUPITER = new Mision("la Voyager 1", "pasar junto a él",
            LocalDate.of(1977, 9, 5), LocalDate.of(1979, 3, 5));

    public static final List<PlanetaSolar> PLANETAS = List.of(
            // MESSENGER: la página da en sus fechas clave "Mar. 11, 2011" y en el texto "00:45 UT March 18, 2011";
            // se usa la del texto, con hora. Los dos dan 6,6 años
            new PlanetaSolar("Mercurio", 0.0553, 0.383, 88.0, 57.909, 0.378, 77.3, 221.9, null, PREHISTORIA,
                    new Mision("la sonda MESSENGER", "entrar en su órbita",
                            LocalDate.of(2004, 8, 3), LocalDate.of(2011, 3, 18)),
                    false, null),
            new PlanetaSolar("Venus", 0.815, 0.949, 224.7, 108.210, 0.907, 38.2, 261.0, null, PREHISTORIA,
                    new Mision("la sonda Magellan", "entrar en su órbita",
                            LocalDate.of(1989, 5, 4), LocalDate.of(1990, 8, 10)),
                    false, null),
            new PlanetaSolar("Tierra", 1, 1, 365.2, PlanetaSolar.SEMIEJE_TIERRA, 1, null, null, null,
                    "es tu planeta", null, true, null),
            // Presión en superficie: 6,36 mb en Marte y 1.014 mb en la Tierra (marsfact.html y earthfact.html)
            new PlanetaSolar("Marte", 0.107, 0.532, 687.0, 227.956, 0.377, 54.6, 401.4, null, PREHISTORIA,
                    new Mision("el róver Perseverance", "aterrizar",
                            LocalDate.of(2020, 7, 30), LocalDate.of(2021, 2, 18)),
                    false, "en la zona habitable, pero su atmósfera tiene unas 160 veces menos presión que la de la Tierra"),
            new PlanetaSolar("Júpiter", 317.8, 11.21, 4331, 778.479, 2.36, 588.5, 968.5, null, PREHISTORIA,
                    VOYAGER_1_A_JUPITER, false, null),
            new PlanetaSolar("Saturno", 95.2, 9.45, 10747, 1432.041, 0.916, 1205.5, 1658.6, null, PREHISTORIA,
                    new Mision("la Voyager 1", "pasar junto a él", VOYAGER_1_A_JUPITER.salida(), LocalDate.of(1980, 11, 12)),
                    false, null),
            new PlanetaSolar("Urano", 14.5, 4.01, 30589, 2867.043, 0.889, 2580.6, 3153.5, 1781,
                    "con telescopio, por William Herschel",
                    new Mision("la Voyager 2", "pasar junto a él", LocalDate.of(1977, 8, 20), LocalDate.of(1986, 1, 24)),
                    false, null),
            new PlanetaSolar("Neptuno", 17.1, 3.88, 59800, 4514.953, 1.12, 4319.0, 4711.0, 1846,
                    "predicho con cálculos por Le Verrier y Adams; lo vio Galle",
                    new Mision("la Voyager 2", "pasar junto a él", LocalDate.of(1977, 8, 20), LocalDate.of(1989, 8, 25)),
                    false, null));

    private SistemaSolar() {
    }

    // El Sol está a 1 UA de la Tierra, y un pársec son 648.000/π UA (definición de la IAU de 2015)
    public static final double DISTANCIA_DEL_SOL_EN_PARSECS = Math.PI / 648_000;

    // Con 1 UA, su posición queda prácticamente en el origen, donde está la Tierra, sea cual sea la dirección:
    // el error es de 1 UA, nada a escala de años luz. Por eso la dirección (0°, 0°) no importa
    public static Estrella sol() {
        return new Estrella(NOMBRE_DEL_SOL, TEMPERATURA_DEL_SOL, DISTANCIA_DEL_SOL_EN_PARSECS, 0.0, 0.0);
    }

    public static boolean esElSol(Estrella estrella) {
        return estrella != null && NOMBRE_DEL_SOL.equalsIgnoreCase(estrella.getNombre());
    }

    // Solo si su estrella es el Sol: un planeta creado a mano que se llame "Marte" no es Marte
    public static Optional<PlanetaSolar> de(Planeta planeta) {
        if (planeta == null || !esElSol(planeta.getEstrella())) {
            return Optional.empty();
        }
        return PLANETAS.stream()
                .filter(solar -> solar.nombre().equalsIgnoreCase(planeta.getNombre()))
                .findFirst();
    }

    // Todo medido: ni estimado, ni mínimo, ni límite
    public static Planeta nuevoPlaneta(PlanetaSolar solar, Estrella sol) {
        Planeta planeta = new Planeta(solar.nombre(), solar.radio(), solar.masa(), solar.periodoOrbital(),
                solar.energiaRecibida(), solar.anioDescubrimiento(), null, sol);
        planeta.setMasaEstimada(false);
        planeta.setMasaMinima(false);
        planeta.setMasaMaxima(false);
        planeta.setRadioEstimado(false);
        planeta.setRadioMinimo(false);
        return planeta;
    }
}
