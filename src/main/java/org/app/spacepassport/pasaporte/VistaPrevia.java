package org.app.spacepassport.pasaporte;

import org.app.spacepassport.ficha.Ficha;

// La tarjeta que tendría el viajero en un planeta, sin sellarlo
public record VistaPrevia(PlanetaResumen planeta, Ficha ficha) {
}
