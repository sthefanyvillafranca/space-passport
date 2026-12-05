package org.app.spacepassport.ficha;

// Conversiones compartidas por la ficha y la ruta
public final class Espacio {

    private static final double ANIOS_LUZ_POR_PARSEC = 3.26156;
    // km/s
    private static final double VELOCIDAD_LUZ = 299_792.458;
    // km/s, aproximada
    private static final double VELOCIDAD_VOYAGER_1 = 17.0;

    private Espacio() {
    }

    public static double aniosLuz(double parsecs) {
        return parsecs * ANIOS_LUZ_POR_PARSEC;
    }

    // La luz recorre un año luz en un año; la Voyager 1 tarda VELOCIDAD_LUZ / VELOCIDAD_VOYAGER_1 veces más
    public static double aniosDeViaje(double aniosLuz) {
        return aniosLuz * VELOCIDAD_LUZ / VELOCIDAD_VOYAGER_1;
    }
}
