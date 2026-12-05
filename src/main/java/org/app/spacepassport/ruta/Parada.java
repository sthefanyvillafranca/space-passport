package org.app.spacepassport.ruta;

import org.app.spacepassport.ficha.Posicion;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;

// Un punto de la ruta: la Tierra o el planeta de un sello. posicion y distanciaTierra pueden faltar
record Parada(String planeta, String sistema, Posicion posicion, Double distanciaTierra) {

    static final Parada TIERRA = new Parada("Tierra", "Sistema solar", Posicion.TIERRA, 0.0);

    static Parada de(Planeta planeta) {
        Estrella estrella = planeta.getEstrella();
        return new Parada(planeta.getNombre(), estrella.getNombre(),
                Posicion.de(estrella).orElse(null), estrella.getDistancia());
    }

    boolean esTierra() {
        return TIERRA.equals(this);
    }

    boolean mismoSistemaQue(Parada otra) {
        return sistema.equalsIgnoreCase(otra.sistema);
    }
}
