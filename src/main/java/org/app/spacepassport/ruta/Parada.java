package org.app.spacepassport.ruta;

import org.app.spacepassport.ficha.Posicion;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.sistemasolar.SistemaSolar;

// Un punto de la ruta: la Tierra o el planeta de un sello. posicion y distanciaTierra pueden faltar
record Parada(String planeta, String sistema, Posicion posicion, Double distanciaTierra) {

    static final Parada TIERRA = new Parada("Tierra", SistemaSolar.NOMBRE_DEL_SISTEMA, Posicion.TIERRA, 0.0);

    // Un planeta del Sol está en el mismo sistema que la Tierra: el tramo no es un viaje entre estrellas
    static Parada de(Planeta planeta) {
        Estrella estrella = planeta.getEstrella();
        String sistema = SistemaSolar.esElSol(estrella) ? SistemaSolar.NOMBRE_DEL_SISTEMA : estrella.getNombre();
        return new Parada(planeta.getNombre(), sistema,
                Posicion.de(estrella).orElse(null), estrella.getDistancia());
    }

    boolean esTierra() {
        return TIERRA.equals(this);
    }

    boolean mismoSistemaQue(Parada otra) {
        return sistema.equalsIgnoreCase(otra.sistema);
    }
}
