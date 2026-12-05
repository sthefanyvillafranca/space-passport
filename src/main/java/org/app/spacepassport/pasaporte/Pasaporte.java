package org.app.spacepassport.pasaporte;

import java.util.List;

public record Pasaporte(
        Long viajeroId,
        String viajero,
        // años terrestres cumplidos
        int edad,
        int anioNacimiento,
        // kilos
        Double peso,
        List<SelloPasaporte> sellos) {
}
