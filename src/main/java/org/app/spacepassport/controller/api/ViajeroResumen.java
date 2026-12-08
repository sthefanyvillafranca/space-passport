package org.app.spacepassport.controller.api;

import org.app.spacepassport.model.Viajero;

import java.time.LocalDate;

// La API devuelve este record y no la entidad: si Viajero cambia (por ejemplo, con una relación), el JSON no cambia
public record ViajeroResumen(
        Long id,
        String nombre,
        LocalDate fechaNacimiento,
        // kilos
        Double peso) {

    public static ViajeroResumen desde(Viajero viajero) {
        return new ViajeroResumen(viajero.getId(), viajero.getNombre(), viajero.getFechaNacimiento(), viajero.getPeso());
    }
}
