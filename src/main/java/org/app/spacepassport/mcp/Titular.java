package org.app.spacepassport.mcp;

import org.app.spacepassport.model.Viajero;

// Lo justo para que Claude elija un pasaporte: la entidad Viajero no se devuelve tal cual
public record Titular(Long id, String nombre) {

    public static Titular desde(Viajero viajero) {
        return new Titular(viajero.getId(), viajero.getNombre());
    }
}
