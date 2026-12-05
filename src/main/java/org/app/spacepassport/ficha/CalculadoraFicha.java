package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.springframework.stereotype.Component;

@Component
public class CalculadoraFicha {

    // Cada valor queda en null si a la NASA le falta el dato que necesita
    public Ficha calcular(Planeta planeta, DatosViajero viajero) {
        Estrella estrella = planeta.getEstrella();
        TipoPlaneta tipo = TipoPlaneta.segunRadio(planeta.getRadio());
        Boolean enZonaHabitable = enZonaHabitable(planeta.getEnergiaRecibida());
        Double gravedad = gravedad(planeta.getMasa(), planeta.getRadio());
        Double distanciaAniosLuz = distanciaAniosLuz(estrella);
        return new Ficha(
                planeta.getNombre(),
                estrella == null ? null : estrella.getNombre(),
                tipo,
                habitable(enZonaHabitable, tipo),
                enZonaHabitable,
                edadEnElPlaneta(viajero.diasVividos(), planeta.getPeriodoOrbital()),
                gravedad,
                pesoEnElPlaneta(viajero.pesoKg(), gravedad),
                pesoEstimado(planeta.getMasaEstimada(), planeta.getRadioEstimado()),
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

    private Boolean enZonaHabitable(Double energiaRecibida) {
        if (energiaRecibida == null) {
            return null;
        }
        return Espacio.enZonaHabitable(energiaRecibida);
    }

    // Un gigante gaseoso o un subneptuno en la zona habitable no tiene una superficie sólida donde vivir
    private Boolean habitable(Boolean enZonaHabitable, TipoPlaneta tipo) {
        if (enZonaHabitable == null) {
            return null;
        }
        if (!enZonaHabitable) {
            return false;
        }
        if (tipo == null) {
            return null;
        }
        return tipo == TipoPlaneta.ROCOSO;
    }

    // El peso sale de la masa y del radio: basta con que uno de los dos sea estimado
    private Boolean pesoEstimado(Boolean masaEstimada, Boolean radioEstimado) {
        if (Boolean.TRUE.equals(masaEstimada) || Boolean.TRUE.equals(radioEstimado)) {
            return true;
        }
        if (Boolean.FALSE.equals(masaEstimada) && Boolean.FALSE.equals(radioEstimado)) {
            return false;
        }
        return null;
    }
}
