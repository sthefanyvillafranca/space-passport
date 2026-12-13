package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;

import java.util.Optional;

// Punto en el espacio en pársecs, con la Tierra en el origen
public record Posicion(double x, double y, double z) {

    public static final Posicion TIERRA = new Posicion(0, 0, 0);

    // De coordenadas del cielo (ascensión recta y declinación, en grados) y distancia a coordenadas x, y, z
    public static Optional<Posicion> de(Estrella estrella) {
        double ascensionRecta;
        double declinacion;
        double distancia;

        if (estrella == null || estrella.getAscensionRecta() == null
                || estrella.getDeclinacion() == null || estrella.getDistancia() == null) {
            return Optional.empty();
        }
        ascensionRecta = Math.toRadians(estrella.getAscensionRecta());
        declinacion = Math.toRadians(estrella.getDeclinacion());
        distancia = estrella.getDistancia();
        return Optional.of(new Posicion(
                distancia * Math.cos(declinacion) * Math.cos(ascensionRecta),
                distancia * Math.cos(declinacion) * Math.sin(ascensionRecta),
                distancia * Math.sin(declinacion)));
    }

    // Teorema de Pitágoras en tres dimensiones
    public double distanciaA(Posicion otra) {
        return Math.sqrt(Math.pow(x - otra.x, 2) + Math.pow(y - otra.y, 2) + Math.pow(z - otra.z, 2));
    }
}
