package org.app.spacepassport.controller.api;

import org.app.spacepassport.ficha.Espacio;
import org.app.spacepassport.model.Planeta;

// habitable es null si a la NASA le falta el dato que decide, igual que en la ficha
public record PlanetaCatalogoResumen(Long id, String nombre, String estrella, Double radio, Double masa,
                                     Double periodoOrbital, Double energiaRecibida, Integer anioDescubrimiento,
                                     String metodo, Boolean masaEstimada, Boolean radioEstimado,
                                     Boolean habitable) {

    public static PlanetaCatalogoResumen desde(Planeta planeta) {
        return new PlanetaCatalogoResumen(planeta.getId(), planeta.getNombre(),
                planeta.getEstrella().getNombre(), planeta.getRadio(), planeta.getMasa(),
                planeta.getPeriodoOrbital(), planeta.getEnergiaRecibida(), planeta.getAnioDescubrimiento(),
                planeta.getMetodo(), planeta.getMasaEstimada(), planeta.getRadioEstimado(),
                Espacio.habitable(planeta.getEnergiaRecibida(), planeta.getRadio(),
                        planeta.getEstrella().getTemperatura()));
    }
}
