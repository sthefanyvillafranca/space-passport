package org.app.spacepassport.controller.api;

import org.app.spacepassport.ficha.Espacio;
import org.app.spacepassport.ficha.TipoPlaneta;
import org.app.spacepassport.model.Planeta;

public record PlanetaCatalogoResumen(Long id, String nombre, String estrella, Double radio, Double masa,
                                     Double periodoOrbital, Double energiaRecibida, Integer anioDescubrimiento,
                                     String metodo, Boolean masaEstimada, Boolean radioEstimado,
                                     boolean habitable) {

    public static PlanetaCatalogoResumen desde(Planeta planeta) {
        return desde(planeta, esHabitable(planeta));
    }

    public static PlanetaCatalogoResumen desde(Planeta planeta, boolean habitable) {
        return new PlanetaCatalogoResumen(planeta.getId(), planeta.getNombre(),
                planeta.getEstrella().getNombre(), planeta.getRadio(), planeta.getMasa(),
                planeta.getPeriodoOrbital(), planeta.getEnergiaRecibida(), planeta.getAnioDescubrimiento(),
                planeta.getMetodo(), planeta.getMasaEstimada(), planeta.getRadioEstimado(), habitable);
    }

    public static boolean esHabitable(Planeta planeta) {
        Boolean enZona = planeta.getEnergiaRecibida() == null ? null
                : Espacio.enZonaHabitable(planeta.getEnergiaRecibida());
        Boolean tipoConocido = TipoPlaneta.segunRadio(planeta.getRadio()) == null ? null
                : TipoPlaneta.segunRadio(planeta.getRadio()) == TipoPlaneta.ROCOSO;
        return Boolean.TRUE.equals(enZona) && Boolean.TRUE.equals(tipoConocido);
    }
}
