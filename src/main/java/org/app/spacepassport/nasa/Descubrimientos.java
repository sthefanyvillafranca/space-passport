package org.app.spacepassport.nasa;

import java.util.List;

// total y planetas: todos los descubrimientos de ese año, ordenados por cercanía cuando hay datos
public record Descubrimientos(int anio, int total, List<Descubierto> planetas) {
}
