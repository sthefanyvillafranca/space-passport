package org.app.spacepassport.controller.api;

import org.app.spacepassport.model.Estrella;

public record EstrellaResumen(Long id, String nombre, Double temperatura, Double distancia,
                              Double ascensionRecta, Double declinacion) {

    public static EstrellaResumen desde(Estrella estrella) {
        return new EstrellaResumen(estrella.getId(), estrella.getNombre(), estrella.getTemperatura(),
                estrella.getDistancia(), estrella.getAscensionRecta(), estrella.getDeclinacion());
    }
}
