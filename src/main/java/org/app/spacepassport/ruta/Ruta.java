package org.app.spacepassport.ruta;

import java.util.List;

// Los totales quedan en null si algún tramo no se pudo calcular
public record Ruta(
        List<TramoRuta> tramos,
        // paradas intermedias: Tierra → A → B tiene una escala (A)
        int escalas,
        Double distanciaTotalAniosLuz,
        Double viajeTotalEnAnios,
        // de la Tierra al último destino sin escalas
        Double distanciaDirectaAniosLuz) {
}
