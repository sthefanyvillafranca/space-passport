package org.app.spacepassport.ficha;

// Conversiones y criterios compartidos por la ficha, la ruta y las curiosidades
public final class Espacio {

    private static final double ANIOS_LUZ_POR_PARSEC = 3.26156;
    // km/s
    private static final double VELOCIDAD_LUZ = 299_792.458;
    // km/s, aproximada
    private static final double VELOCIDAD_VOYAGER_1 = 17.0;

    // Zona habitable conservadora de Kopparapu et al. 2014 (ApJL 787, L29, tabla 1) para un planeta de una masa
    // terrestre. Borde interior: efecto invernadero desbocado (el agua se evapora toda). Borde exterior: efecto
    // invernadero máximo (ni con mucho CO2 se evita que se congele). Los dos dependen de la estrella: la luz de una
    // estrella fría es más roja, el planeta la refleja menos y el agua y el CO2 la absorben mejor, así que se calienta
    // más con la misma energía y su zona habitable está donde llega menos.
    // Energía límite, respecto a la Tierra: S = S☉ + a·T + b·T² + c·T³ + d·T⁴, con T = temperatura − 5.780 K
    private static final double[] BORDE_INTERIOR = {1.107, 1.332e-4, 1.58e-8, -8.308e-12, -1.931e-15};
    private static final double[] BORDE_EXTERIOR = {0.356, 6.171e-5, 1.698e-9, -3.198e-12, -5.575e-16};
    private static final double TEMPERATURA_SOL = 5780;
    // El ajuste vale de 2.600 a 7.200 K. Fuera se usa el borde más cercano: es una aproximación nuestra, el artículo
    // no da límites ahí. Afecta a 67 de los 5.879 planetas con energía recibida (dic 2026), entre ellos TRAPPIST-1 (2.566 K)
    private static final double TEMPERATURA_MINIMA = 2600;
    private static final double TEMPERATURA_MAXIMA = 7200;

    private Espacio() {
    }

    public static double aniosLuz(double parsecs) {
        return parsecs * ANIOS_LUZ_POR_PARSEC;
    }

    public static double minutosLuz(double kilometros) {
        return kilometros / VELOCIDAD_LUZ / 60;
    }

    // La luz recorre un año luz en un año; la Voyager 1 tarda VELOCIDAD_LUZ / VELOCIDAD_VOYAGER_1 veces más
    public static double aniosDeViaje(double aniosLuz) {
        return aniosLuz * VELOCIDAD_LUZ / VELOCIDAD_VOYAGER_1;
    }

    // Los dos bordes para una estrella; null si no se sabe su temperatura
    public static ZonaHabitable zonaHabitable(Double temperaturaEstrella) {
        double t;

        if (temperaturaEstrella == null) {
            return null;
        }
        t = Math.max(TEMPERATURA_MINIMA, Math.min(TEMPERATURA_MAXIMA, temperaturaEstrella)) - TEMPERATURA_SOL;
        return new ZonaHabitable(energiaLimite(BORDE_EXTERIOR, t), energiaLimite(BORDE_INTERIOR, t));
    }

    // null si falta la energía recibida o la temperatura de la estrella
    public static Boolean enZonaHabitable(Double energiaRecibida, Double temperaturaEstrella) {
        ZonaHabitable zona = zonaHabitable(temperaturaEstrella);
        if (energiaRecibida == null || zona == null) {
            return null;
        }
        return zona.contiene(energiaRecibida);
    }

    // S☉ + a·t + b·t² + c·t³ + d·t⁴
    private static double energiaLimite(double[] coeficientes, double t) {
        double energia = 0;
        double potencia = 1;
        for (double coeficiente : coeficientes) {
            energia += coeficiente * potencia;
            potencia *= t;
        }
        return energia;
    }

    // Potencialmente habitable = en la zona habitable y además de tamaño rocoso: un gigante gaseoso o un
    // subneptuno no tiene una superficie sólida donde vivir. No dice que tenga agua ni aire, solo que podría.
    // null si falta el dato que decide
    public static Boolean habitable(Double energiaRecibida, Double radio, Double temperaturaEstrella) {
        return motivoHabitable(energiaRecibida, radio, temperaturaEstrella).habitable();
    }

    // La misma regla, pero diciendo por qué. El orden importa: fuera de la zona ya no es habitable aunque no se sepa
    // el radio, así que el radio solo se mira dentro de la zona
    public static MotivoHabitable motivoHabitable(Double energiaRecibida, Double radio, Double temperaturaEstrella) {
        ZonaHabitable zona;
        TipoPlaneta tipo;

        if (energiaRecibida == null) {
            return MotivoHabitable.SIN_ENERGIA;
        }
        zona = zonaHabitable(temperaturaEstrella);
        if (zona == null) {
            return MotivoHabitable.SIN_TEMPERATURA_DE_LA_ESTRELLA;
        }
        if (energiaRecibida > zona.hasta()) {
            return MotivoHabitable.DEMASIADA_ENERGIA;
        }
        if (energiaRecibida < zona.desde()) {
            return MotivoHabitable.DEMASIADO_POCA_ENERGIA;
        }
        tipo = TipoPlaneta.segunRadio(radio);
        if (tipo == null) {
            return MotivoHabitable.SIN_RADIO;
        }
        return tipo == TipoPlaneta.ROCOSO ? MotivoHabitable.PODRIA_SERLO : MotivoHabitable.DEMASIADO_GRANDE;
    }
}
