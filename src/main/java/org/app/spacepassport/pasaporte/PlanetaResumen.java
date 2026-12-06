package org.app.spacepassport.pasaporte;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;

public record PlanetaResumen(
        Long id,
        String nombre,
        String estrella,
        Double radio,
        Double periodoOrbital,
        Double energiaRecibida,
        // pársecs
        Double distancia,
        Integer anioDescubrimiento,
        String metodo,
        Boolean masaEstimada,
        Boolean radioEstimado) {

    public static PlanetaResumen desde(Planeta planeta) {
        Estrella estrella = planeta.getEstrella();
        return new PlanetaResumen(
                planeta.getId(),
                planeta.getNombre(),
                estrella.getNombre(),
                planeta.getRadio(),
                planeta.getPeriodoOrbital(),
                planeta.getEnergiaRecibida(),
                estrella.getDistancia(),
                planeta.getAnioDescubrimiento(),
                planeta.getMetodo(),
                planeta.getMasaEstimada(),
                planeta.getRadioEstimado());
    }
}
