package org.app.spacepassport.ruta;

import org.app.spacepassport.ficha.Espacio;
import org.app.spacepassport.model.Planeta;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Component
public class CalculadoraRuta {

    // Tierra → primer destino → segundo destino…, en el orden recibido
    public Ruta calcular(List<Planeta> destinosEnOrden) {
        List<Parada> paradas = Stream.concat(Stream.of(Parada.TIERRA), destinosEnOrden.stream().map(Parada::de))
                .toList();
        List<TramoRuta> tramos = IntStream.range(1, paradas.size())
                .mapToObj(indice -> tramo(paradas.get(indice - 1), paradas.get(indice)))
                .toList();
        return new Ruta(
                tramos,
                Math.max(0, tramos.size() - 1),
                suma(tramos, TramoRuta::distanciaAniosLuz),
                suma(tramos, TramoRuta::viajeEnAnios),
                distanciaDirecta(paradas.get(paradas.size() - 1)));
    }

    private TramoRuta tramo(Parada origen, Parada destino) {
        Double distancia = distanciaEnAniosLuz(origen, destino);
        return new TramoRuta(
                origen.planeta(), origen.sistema(),
                destino.planeta(), destino.sistema(),
                distancia,
                distancia == null ? null : Espacio.aniosDeViaje(distancia),
                origen.mismoSistemaQue(destino));
    }

    // Desde la Tierra basta la distancia; entre dos estrellas hace falta la posición de las dos
    private Double distanciaEnAniosLuz(Parada origen, Parada destino) {
        if (origen.mismoSistemaQue(destino)) {
            return 0.0;
        }
        if (origen.esTierra()) {
            return destino.distanciaTierra() == null ? null : Espacio.aniosLuz(destino.distanciaTierra());
        }
        if (origen.posicion() == null || destino.posicion() == null) {
            return null;
        }
        return Espacio.aniosLuz(origen.posicion().distanciaA(destino.posicion()));
    }

    // Si el último destino está en el sistema solar, no hay viaje directo entre estrellas que comparar
    private Double distanciaDirecta(Parada ultima) {
        if (ultima.mismoSistemaQue(Parada.TIERRA) || ultima.distanciaTierra() == null) {
            return null;
        }
        return Espacio.aniosLuz(ultima.distanciaTierra());
    }

    // Si falta algún tramo, el total no se puede saber
    private Double suma(List<TramoRuta> tramos, Function<TramoRuta, Double> valor) {
        if (tramos.isEmpty() || tramos.stream().map(valor).anyMatch(Objects::isNull)) {
            return null;
        }
        return tramos.stream().map(valor).mapToDouble(Double::doubleValue).sum();
    }
}
