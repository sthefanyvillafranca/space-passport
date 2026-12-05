package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.springframework.stereotype.Component;

@Component
public class CalculadoraFicha {

    // Energía recibida respecto a la Tierra (criterio simplificado de la propuesta)
    private static final double ENERGIA_HABITABLE_MINIMA = 0.35;
    private static final double ENERGIA_HABITABLE_MAXIMA = 1.1;

    // Cada valor queda en null si a la NASA le falta el dato que necesita
    public Ficha calcular(Planeta planeta, DatosViajero viajero) {
        Estrella estrella = planeta.getEstrella();
        Double gravedad = gravedad(planeta.getMasa(), planeta.getRadio());
        Double distanciaAniosLuz = distanciaAniosLuz(estrella);
        return new Ficha(
                planeta.getNombre(),
                estrella == null ? null : estrella.getNombre(),
                TipoPlaneta.segunRadio(planeta.getRadio()),
                habitable(planeta.getEnergiaRecibida()),
                edadEnElPlaneta(viajero.diasVividos(), planeta.getPeriodoOrbital()),
                gravedad,
                pesoEnElPlaneta(viajero.pesoKg(), gravedad),
                distanciaAniosLuz,
                duracionViaje(distanciaAniosLuz));
    }

    private Double edadEnElPlaneta(double diasVividos, Double periodoOrbitalDias) {
        if (periodoOrbitalDias == null) {
            return null;
        }
        return diasVividos / periodoOrbitalDias;
    }

    // masa / radio², ambos en unidades terrestres
    private Double gravedad(Double masa, Double radio) {
        if (masa == null || radio == null) {
            return null;
        }
        return masa / (radio * radio);
    }

    private Double pesoEnElPlaneta(double pesoKg, Double gravedad) {
        if (gravedad == null) {
            return null;
        }
        return pesoKg * gravedad;
    }

    private Double distanciaAniosLuz(Estrella estrella) {
        if (estrella == null || estrella.getDistancia() == null) {
            return null;
        }
        return Espacio.aniosLuz(estrella.getDistancia());
    }

    private Double duracionViaje(Double distanciaAniosLuz) {
        if (distanciaAniosLuz == null) {
            return null;
        }
        return Espacio.aniosDeViaje(distanciaAniosLuz);
    }

    private Boolean habitable(Double energiaRecibida) {
        if (energiaRecibida == null) {
            return null;
        }
        return energiaRecibida >= ENERGIA_HABITABLE_MINIMA && energiaRecibida <= ENERGIA_HABITABLE_MAXIMA;
    }
}
