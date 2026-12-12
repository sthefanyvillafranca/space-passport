package org.app.spacepassport.sistemasolar;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Una misión real que llegó al planeta: cuánto tardó de verdad, en vez de una línea recta a velocidad constante.
// nombre lleva su artículo ("la Voyager 1") y accion dice qué cuenta como llegar ("aterrizar", "pasar junto a él")
public record Mision(String nombre, String accion, LocalDate salida, LocalDate llegada) {

    public long diasDeViaje() {
        return ChronoUnit.DAYS.between(salida, llegada);
    }
}
