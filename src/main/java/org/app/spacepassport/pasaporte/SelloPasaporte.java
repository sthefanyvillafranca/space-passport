package org.app.spacepassport.pasaporte;

import org.app.spacepassport.ficha.Ficha;
import org.app.spacepassport.model.Sello;

import java.time.LocalDate;

public record SelloPasaporte(Long id, LocalDate fecha, PlanetaResumen planeta, Ficha ficha) {

    public static SelloPasaporte desde(Sello sello, Ficha ficha) {
        return new SelloPasaporte(sello.getId(), sello.getFecha(), PlanetaResumen.desde(sello.getPlaneta()), ficha);
    }
}
