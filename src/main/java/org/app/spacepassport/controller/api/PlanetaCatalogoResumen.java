package org.app.spacepassport.controller.api;

import org.app.spacepassport.ficha.Espacio;
import org.app.spacepassport.ficha.MotivoHabitable;
import org.app.spacepassport.model.Planeta;

// habitable es null si a la NASA le falta el dato que decide, igual que en la ficha; motivoHabitable dice por qué
public record PlanetaCatalogoResumen(Long id, String nombre, String estrella, Double radio, Double masa,
                                     Double periodoOrbital, Double energiaRecibida, Integer anioDescubrimiento,
                                     String metodo, Boolean masaEstimada, Boolean radioEstimado,
                                     Boolean habitable, MotivoHabitable motivoHabitable) {

    public static PlanetaCatalogoResumen desde(Planeta planeta) {
        MotivoHabitable motivo = Espacio.motivoHabitable(planeta.getEnergiaRecibida(), planeta.getRadio(),
                planeta.getEstrella().getTemperatura());
        return new PlanetaCatalogoResumen(planeta.getId(), planeta.getNombre(),
                planeta.getEstrella().getNombre(), planeta.getRadio(), planeta.getMasa(),
                planeta.getPeriodoOrbital(), planeta.getEnergiaRecibida(), planeta.getAnioDescubrimiento(),
                planeta.getMetodo(), planeta.getMasaEstimada(), planeta.getRadioEstimado(),
                motivo.habitable(), motivo);
    }
}
