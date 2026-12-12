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
        Boolean radioEstimado,
        // true si de la masa solo se conoce el mínimo: la masa real es igual o mayor. Con el radio medido,
        // el peso real también; con el radio calculado a partir de ese mínimo, no siempre
        // (entre 2 y 132 masas terrestres, la NASA usa radio ∝ masa^0,589: más masa da menos gravedad)
        Boolean masaMinima,
        // true si la masa es un límite superior: la masa real es igual o menor
        Boolean masaMaxima,
        // true si el radio es un límite inferior: el radio real es igual o mayor
        Boolean radioMinimo) {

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
                planeta.getRadioEstimado(),
                planeta.getMasaMinima(),
                planeta.getMasaMaxima(),
                planeta.getRadioMinimo());
    }
}
