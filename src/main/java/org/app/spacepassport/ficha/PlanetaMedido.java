package org.app.spacepassport.ficha;

// Una fila de datos/planetas-medidos.csv: un planeta con la masa y el radio medidos, en unidades terrestres
public record PlanetaMedido(String nombre, double radio, double masa) {

    // El modelo trabaja con logaritmos: un cero o un negativo no tienen logaritmo
    public PlanetaMedido {
        if (radio <= 0 || masa <= 0) {
            throw new IllegalArgumentException("Radio y masa tienen que ser positivos: " + nombre);
        }
    }
}
