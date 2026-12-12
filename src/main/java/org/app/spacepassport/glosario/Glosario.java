package org.app.spacepassport.glosario;

import java.util.List;

// Qué significa cada dato de la tarjeta. Un solo sitio para la página /glosario y para la herramienta "glosario"
// del MCP: así una persona y una IA leen las mismas definiciones. Cada una con su fuente, las mismas del README.
// Los números son de la NASA a 12 de diciembre de 2026
public final class Glosario {

    private static final String KOPPARAPU = "Kopparapu et al. (2014), Astrophysical Journal Letters 787, L29";
    private static final String COMO_SE_ENCUENTRAN =
            "NASA, How We Find and Characterize (science.nasa.gov/exoplanets/how-we-find-and-characterize)";
    private static final String CUANTOS = "Recuento en NASA Exoplanet Archive, tabla pscomppars";

    public static final List<SeccionGlosario> SECCIONES = List.of(
            new SeccionGlosario("Tu edad y tu peso allí", List.of(
                    new EntradaGlosario("edad", "Edad allí",
                            "Cuántos años de ese planeta has cumplido: los días que llevas vivos entre los días que dura "
                                    + "su año, lo que tarda en dar una vuelta a su estrella. Como en la Tierra, cuenta los "
                                    + "años cumplidos.",
                            "NASA Exoplanet Archive (periodo orbital, pl_orbper)"),
                    new EntradaGlosario("gravedad", "Gravedad",
                            "Cuánto tira el planeta de ti, en veces lo que tira la Tierra: su masa entre su radio al "
                                    + "cuadrado, las dos en unidades terrestres. En el sistema solar se usa la que mide "
                                    + "la NASA, que también cuenta el giro del planeta.",
                            "NASA Exoplanet Archive; NASA Planetary Fact Sheet"),
                    new EntradaGlosario("peso", "Peso allí",
                            "Lo que marcaría una báscula: tu peso en la Tierra por la gravedad del planeta. Tu cuerpo es "
                                    + "el mismo; lo que cambia es cuánto tira de ti el planeta.",
                            "Cálculo de Space-Passport con los datos de la NASA"),
                    new EntradaGlosario("sin-suelo", "Sin suelo: en lo alto de su atmósfera",
                            "Los planetas tipo Neptuno y los gigantes no tienen una superficie donde ponerse de pie. "
                                    + "El peso es el de lo alto de su atmósfera: en el sistema solar, la NASA da la gravedad "
                                    + "a 1 bar de presión, más o menos la del aire a nivel del mar en la Tierra.",
                            "NASA Planetary Fact Sheet, notas")
            )),
            new SeccionGlosario("De dónde sale la masa y el radio", List.of(
                    new EntradaGlosario("masa-medida", "Masa medida",
                            "La masa que publica un artículo científico como medida. La tarjeta da el peso tal cual, "
                                    + "sin ningún signo delante.",
                            "NASA Exoplanet Archive (pl_bmassprov = \"Mass\")"),
                    new EntradaGlosario("masa-estimada", "≈ Masa que estima la NASA",
                            "Nadie la ha medido: la NASA la calcula a partir del radio, con una fórmula sacada de planetas "
                                    + "que sí se midieron. Dos planetas del mismo tamaño pueden pesar muy distinto, así "
                                    + "que el número es aproximado.",
                            "NASA Exoplanet Archive (\"M-R relationship\"); Chen y Kipping (2017)"),
                    new EntradaGlosario("masa-minima", "≥ Masa mínima",
                            "Con el método de la velocidad radial solo se mide la masa por el seno de la inclinación de "
                                    + "la órbita, que es un mínimo: la masa real es igual o mayor.",
                            "NASA Exoplanet Archive (pl_bmassprov = \"Msini\")"),
                    new EntradaGlosario("masa-maxima", "≤ Masa máxima",
                            "Un límite superior: solo se sabe cuánto pesa como mucho. Por ejemplo, Kepler-22 b pesa como "
                                    + "mucho 9,1 veces la Tierra.",
                            "NASA Exoplanet Archive (pl_bmasselim = 1)"),
                    new EntradaGlosario("radio-estimado", "≈ Radio que estima la NASA",
                            "Nadie lo ha medido: la NASA lo calcula a partir de la masa, con la misma fórmula al revés. "
                                    + "Si la masa es un mínimo, el radio sale de ese mínimo.",
                            "NASA Exoplanet Archive (pl_rade_reflink = \"Calculated Value\")"),
                    new EntradaGlosario("radio-minimo", "≥ Radio mínimo",
                            "Un límite inferior: el radio real es igual o mayor.",
                            "NASA Exoplanet Archive (pl_radelim = -1)")
            )),
            new SeccionGlosario("¿Habitable?", List.of(
                    new EntradaGlosario("energia-recibida", "Energía recibida",
                            "Cuánta energía de su estrella le llega al planeta, comparada con la que le llega a la "
                                    + "Tierra. 1 es lo mismo que la Tierra; Venus recibe 1,91 y Marte, 0,43.",
                            "NASA Exoplanet Archive (pl_insol); NASA Planetary Fact Sheet"),
                    new EntradaGlosario("zona-habitable", "Zona habitable",
                            "La franja de energía recibida en la que un planeta como la Tierra podría tener agua líquida "
                                    + "en la superficie. Depende de la estrella: alrededor del Sol va de 0,356 a 1,107; "
                                    + "alrededor de una estrella fría de 2.600 K, de 0,223 a 0,913.",
                            KOPPARAPU),
                    new EntradaGlosario("demasiada-energia", "Demasiada energía",
                            "Recibe más que el borde interior de su zona habitable. El agua se evaporaría, el vapor "
                                    + "atraparía más calor y se evaporaría aún más, hasta no quedar agua líquida: es el "
                                    + "efecto invernadero desbocado.",
                            KOPPARAPU),
                    new EntradaGlosario("demasiado-poca-energia", "Demasiado poca energía",
                            "Recibe menos que el borde exterior de su zona habitable: ni con mucho CO₂ en el aire se "
                                    + "calentaría lo bastante para que el agua no se congelase. Es el límite del efecto "
                                    + "invernadero máximo.",
                            KOPPARAPU),
                    new EntradaGlosario("podria-serlo", "Podría serlo",
                            "Está en la zona habitable de su estrella y es de tamaño rocoso. No quiere decir que tenga "
                                    + "agua, aire ni vida: solo que por esas dos razones no se puede descartar. Ningún "
                                    + "exoplaneta se sabe habitable.",
                            KOPPARAPU + "; Rogers (2015)"),
                    new EntradaGlosario("sin-datos", "Sin datos",
                            "A la NASA le falta el dato que decide: la energía que recibe, la temperatura de su estrella "
                                    + "o el radio.",
                            "NASA Exoplanet Archive")
            )),
            new SeccionGlosario("Tipo de planeta, según su radio", List.of(
                    new EntradaGlosario("rocoso", "Rocoso",
                            "Menos de 1,6 veces el radio de la Tierra. Por encima, la mayoría de los planetas son "
                                    + "demasiado poco densos para ser solo roca y hierro.",
                            "Rogers (2015), \"Most 1.6 Earth-radius planets are not rocky\""),
                    new EntradaGlosario("subneptuno", "Subneptuno",
                            "De 1,6 a 3,5 radios terrestres: más pequeños que Neptuno y, en su mayoría, demasiado poco "
                                    + "densos para ser rocosos.",
                            "Fulton et al. (2017); Rogers (2015)"),
                    new EntradaGlosario("tipo-neptuno", "Tipo Neptuno",
                            "De 3,5 a 6 radios terrestres, como Neptuno (3,88) y Urano (4,01).",
                            "Borucki et al. (2011); NASA Planetary Fact Sheet"),
                    new EntradaGlosario("gigante-gaseoso", "Gigante gaseoso",
                            "Desde 6 radios terrestres, como Saturno (9,45) y Júpiter (11,21). Es donde empieza la clase "
                                    + "«del tamaño de Júpiter» de la misión Kepler.",
                            "Borucki et al. (2011); NASA Planetary Fact Sheet")
            )),
            new SeccionGlosario("Distancia y viaje", List.of(
                    new EntradaGlosario("anio-luz", "Año luz",
                            "Lo que recorre la luz en un año: unos 9,46 billones de kilómetros. Es una distancia, no un "
                                    + "tiempo.",
                            "Velocidad de la luz: 299.792,458 km/s"),
                    new EntradaGlosario("parsec", "Pársec",
                            "La unidad de distancia de los astrónomos: 3,26 años luz. La NASA da en pársecs la distancia "
                                    + "a cada estrella.",
                            "NASA Exoplanet Archive (sy_dist)"),
                    new EntradaGlosario("minuto-luz", "Minuto luz y hora luz",
                            "Lo que recorre la luz en un minuto, unos 18 millones de kilómetros, o en una hora. La luz "
                                    + "del Sol tarda unos 8 minutos en llegar a la Tierra.",
                            "Velocidad de la luz; NASA Planetary Fact Sheet"),
                    new EntradaGlosario("voyager", "A la velocidad de la Voyager 1",
                            "Lo que tardaría la nave Voyager 1, a unos 17 km/s y en línea recta, en llegar a la estrella "
                                    + "del planeta.",
                            "NASA, misión Voyager: se aleja «más de 3 UA al año»"),
                    new EntradaGlosario("mision-real", "Lo que tardó una misión",
                            "En el sistema solar, el tiempo que tardó una nave de verdad en llegar, desde su lanzamiento. "
                                    + "Las naves no van en línea recta: siguen órbitas curvas alrededor del Sol.",
                            "NASA, páginas de MESSENGER, Magellan, Mars 2020 y Voyager")
            )),
            new SeccionGlosario("Cómo se descubrió", List.of(
                    new EntradaGlosario("transito", "Tránsito",
                            "El planeta pasa por delante de su estrella y su luz baja un poco. Así se han descubierto "
                                    + "4.800 de los 6.477 exoplanetas.",
                            COMO_SE_ENCUENTRAN + "; " + CUANTOS),
                    new EntradaGlosario("velocidad-radial", "Velocidad radial",
                            "El planeta tira de su estrella y la hace bambolearse; se nota en su luz, que se estira y se "
                                    + "encoge al alejarse y acercarse. Así se han descubierto 1.206.",
                            COMO_SE_ENCUENTRAN + "; " + CUANTOS),
                    new EntradaGlosario("microlente", "Microlente gravitacional",
                            "La gravedad de una estrella cercana amplía la luz de otra que pasa por detrás; un planeta de "
                                    + "la cercana añade un segundo pico más pequeño. Así se han descubierto 296.",
                            COMO_SE_ENCUENTRAN + "; " + CUANTOS),
                    new EntradaGlosario("imagen-directa", "Imagen directa",
                            "Se capta la luz del propio planeta tapando el brillo de su estrella. Así se han descubierto "
                                    + "99, sobre todo gigantes jóvenes, todavía calientes.",
                            COMO_SE_ENCUENTRAN + "; " + CUANTOS),
                    new EntradaGlosario("prehistoria", "Prehistoria",
                            "Mercurio, Venus, Marte, Júpiter y Saturno se ven a simple vista y se conocen desde la "
                                    + "prehistoria. Urano se descubrió con telescopio (1781) y Neptuno, con cálculos (1846).",
                            "NASA Planetary Fact Sheet; science.nasa.gov/uranus y /neptune")
            )));

    private Glosario() {
    }
}
