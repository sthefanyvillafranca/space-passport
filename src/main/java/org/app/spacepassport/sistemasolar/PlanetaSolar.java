package org.app.spacepassport.sistemasolar;

// Lo que la NASA sabe de un planeta del sistema solar y no tiene un exoplaneta: la gravedad medida, cuánto se
// acerca y se aleja de la Tierra y una misión que llegó de verdad. Unidades terrestres salvo donde se dice
public record PlanetaSolar(
        String nombre,
        double masa,
        // radio ecuatorial
        double radio,
        // días
        double periodoOrbital,
        // millones de km
        double semiejeMayor,
        // veces la terrestre, medida en el ecuador y contando el giro; en los gigantes, a 1 bar de presión
        double gravedad,
        // millones de km de la Tierra; null en la Tierra
        Double distanciaMinima,
        Double distanciaMaxima,
        // null: conocido desde la prehistoria
        Integer anioDescubrimiento,
        String descubrimiento,
        // null en la Tierra
        Mision mision,
        // solo la Tierra: el único planeta que sabemos habitado
        boolean habitado,
        // lo que se sabe además de la regla de la zona habitable; puede ser null
        String notaHabitable) {

    // Semieje mayor de la Tierra, millones de km (NASA, Earth Fact Sheet)
    static final double SEMIEJE_TIERRA = 149.598;

    // La energía que llega baja con el cuadrado de la distancia al Sol; a la distancia de la Tierra, 1
    public double energiaRecibida() {
        return Math.pow(SEMIEJE_TIERRA / semiejeMayor, 2);
    }

    public boolean esLaTierra() {
        return distanciaMinima == null;
    }
}
