package org.app.spacepassport.ficha;

// Lo que cambia en la tarjeta de un planeta del sistema solar. Los años luz y la Voyager a velocidad constante
// sirven para ir a otra estrella; aquí la distancia cambia según la órbita y hay misiones que llegaron de verdad
public record DatosSistemaSolar(
        boolean esLaTierra,
        // de la Tierra al planeta, cuando están más cerca y más lejos; null en la Tierra
        Double distanciaMinimaMillonesKm,
        Double distanciaMaximaMillonesKm,
        Double distanciaMinimaMinutosLuz,
        Double distanciaMaximaMinutosLuz,
        // la misión real; null en la Tierra
        String mision,
        String accionMision,
        Integer anioSalida,
        Integer anioLlegada,
        Long diasDeViaje,
        String descubrimiento,
        // solo la Tierra
        boolean habitado,
        String notaHabitable) {
}
