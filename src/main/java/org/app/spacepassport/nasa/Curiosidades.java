package org.app.spacepassport.nasa;

import org.app.spacepassport.ficha.Espacio;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;

// Elige el dato más llamativo de un planeta y lo cuenta en una frase.
// Las reglas van de más a menos sorprendente: gana la primera que se cumple
public final class Curiosidades {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");
    private static final double HORAS_POR_DIA = 24;
    private static final double DIAS_POR_ANIO = 365.25;
    private static final double ANIOS_LUZ_CERCANO = 20;
    private static final double ENERGIA_ABRASADORA = 100;
    // Júpiter mide unas 11 veces el radio de la Tierra
    private static final double RADIO_GIGANTE = 10;
    private static final double ANIOS_ORBITA_LARGA = 2;

    private record Regla(Predicate<PlanetaNasa> seCumple, Function<PlanetaNasa, String> frase) {
    }

    private static final List<Regla> REGLAS = List.of(
            new Regla(planeta -> Boolean.TRUE.equals(
                    Espacio.enZonaHabitable(planeta.energiaRecibida(), planeta.temperaturaEstrella())),
                    planeta -> "Está en la zona habitable: recibe " + dosDecimales(planeta.energiaRecibida())
                            + " veces la energía que llega a la Tierra"),
            new Regla(planeta -> planeta.periodoOrbital() != null && planeta.periodoOrbital() < 1,
                    planeta -> "Su año dura solo " + entero(planeta.periodoOrbital() * HORAS_POR_DIA) + " horas"),
            // 99 de los 6.476 de la NASA, y 95 de ellos miden más de 10 radios terrestres:
            // detrás de "gigante" casi ninguno llegaba a esta regla
            new Regla(planeta -> "Imaging".equals(planeta.metodo()),
                    planeta -> "Uno de los pocos planetas fotografiados directamente"),
            new Regla(planeta -> planeta.distancia() != null && Espacio.aniosLuz(planeta.distancia()) < ANIOS_LUZ_CERCANO,
                    planeta -> "Está a solo " + unDecimal(Espacio.aniosLuz(planeta.distancia())) + " años luz de la Tierra"),
            new Regla(planeta -> planeta.energiaRecibida() != null && planeta.energiaRecibida() > ENERGIA_ABRASADORA,
                    planeta -> "Un mundo abrasador: recibe " + entero(planeta.energiaRecibida())
                            + " veces la energía que llega a la Tierra"),
            // Antes que "gigante": muchos gigantes tienen años largos y así la lista sale más variada
            new Regla(planeta -> planeta.periodoOrbital() != null
                    && planeta.periodoOrbital() > ANIOS_ORBITA_LARGA * DIAS_POR_ANIO,
                    planeta -> "Su año dura " + unDecimal(planeta.periodoOrbital() / DIAS_POR_ANIO) + " años terrestres"),
            new Regla(planeta -> planeta.radio() != null && planeta.radio() > RADIO_GIGANTE,
                    planeta -> "Es " + unDecimal(planeta.radio()) + " veces más ancho que la Tierra"),
            new Regla(planeta -> planeta.periodoOrbital() != null,
                    planeta -> "Su año dura " + unDecimal(planeta.periodoOrbital()) + " días terrestres"),
            new Regla(planeta -> planeta.distancia() != null,
                    planeta -> "La Voyager 1 tardaría " + entero(Espacio.aniosDeViaje(Espacio.aniosLuz(planeta.distancia())))
                            + " años en llegar"));

    private Curiosidades() {
    }

    // null si a la NASA le faltan todos los datos que usan las reglas
    public static String de(PlanetaNasa planeta) {
        return REGLAS.stream()
                .filter(regla -> regla.seCumple().test(planeta))
                .findFirst()
                .map(regla -> regla.frase().apply(planeta))
                .orElse(null);
    }

    private static String entero(double valor) {
        return String.format(ESPANOL, "%,.0f", valor);
    }

    private static String unDecimal(double valor) {
        return String.format(ESPANOL, "%,.1f", valor);
    }

    private static String dosDecimales(double valor) {
        return String.format(ESPANOL, "%.2f", valor);
    }
}
