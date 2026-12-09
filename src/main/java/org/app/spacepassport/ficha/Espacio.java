package org.app.spacepassport.ficha;

// Conversiones y criterios compartidos por la ficha, la ruta y las curiosidades
public final class Espacio {

    private static final double ANIOS_LUZ_POR_PARSEC = 3.26156;
    // km/s
    private static final double VELOCIDAD_LUZ = 299_792.458;
    // km/s, aproximada
    private static final double VELOCIDAD_VOYAGER_1 = 17.0;

    // Energía recibida respecto a la Tierra (criterio simplificado de la propuesta)
    private static final double ENERGIA_HABITABLE_MINIMA = 0.35;
    private static final double ENERGIA_HABITABLE_MAXIMA = 1.1;

    private Espacio() {
    }

    public static double aniosLuz(double parsecs) {
        return parsecs * ANIOS_LUZ_POR_PARSEC;
    }

    // La luz recorre un año luz en un año; la Voyager 1 tarda VELOCIDAD_LUZ / VELOCIDAD_VOYAGER_1 veces más
    public static double aniosDeViaje(double aniosLuz) {
        return aniosLuz * VELOCIDAD_LUZ / VELOCIDAD_VOYAGER_1;
    }

    public static boolean enZonaHabitable(double energiaRecibida) {
        return energiaRecibida >= ENERGIA_HABITABLE_MINIMA && energiaRecibida <= ENERGIA_HABITABLE_MAXIMA;
    }

    // Habitable = en la zona habitable y además rocoso: un gigante gaseoso o un subneptuno no tiene
    // una superficie sólida donde vivir. null si falta el dato que decide
    public static Boolean habitable(Double energiaRecibida, Double radio) {
        if (energiaRecibida == null) {
            return null;
        }
        if (!enZonaHabitable(energiaRecibida)) {
            return false;
        }
        TipoPlaneta tipo = TipoPlaneta.segunRadio(radio);
        if (tipo == null) {
            return null;
        }
        return tipo == TipoPlaneta.ROCOSO;
    }
}
