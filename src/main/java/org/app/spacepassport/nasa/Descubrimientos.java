package org.app.spacepassport.nasa;

import java.util.List;

// total: todos los descubiertos ese año · planetas: solo los más cercanos
public record Descubrimientos(int anio, int total, List<Descubierto> planetas) {
}
