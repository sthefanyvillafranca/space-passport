package org.app.spacepassport.ruta;

// Un tramo entre dos paradas; distancia y viaje quedan en null si falta la posición de alguna estrella
public record TramoRuta(
        String origen,
        String sistemaOrigen,
        String destino,
        String sistemaDestino,
        Double distanciaAniosLuz,
        // años a la velocidad de la Voyager 1
        Double viajeEnAnios,
        boolean mismoSistema) {
}
