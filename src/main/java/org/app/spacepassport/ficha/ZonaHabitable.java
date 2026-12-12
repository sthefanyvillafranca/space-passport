package org.app.spacepassport.ficha;

// Entre qué energías está la zona habitable de una estrella, en veces la que recibe la Tierra (Espacio.zonaHabitable).
// Alrededor del Sol, de 0,356 a 1,107; alrededor de una estrella de 2.600 K, de 0,223 a 0,913
public record ZonaHabitable(double desde, double hasta) {

    public boolean contiene(double energiaRecibida) {
        return energiaRecibida >= desde && energiaRecibida <= hasta;
    }
}
