package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.springframework.stereotype.Component;

@Component
public class CalculadoraFicha {

    private final ModeloMasaRadio modeloMasaRadio;

    public CalculadoraFicha(ModeloMasaRadio modeloMasaRadio) {
        this.modeloMasaRadio = modeloMasaRadio;
    }

    // Cada valor queda en null si a la NASA le falta el dato que necesita
    public Ficha calcular(Planeta planeta, DatosViajero viajero) {
        Estrella estrella = planeta.getEstrella();
        TipoPlaneta tipo = TipoPlaneta.segunRadio(planeta.getRadio());
        Boolean enZonaHabitable = enZonaHabitable(planeta.getEnergiaRecibida());
        Double gravedad = gravedad(planeta.getMasa(), planeta.getRadio());
        Double peso = pesoEnElPlaneta(viajero.pesoKg(), gravedad);
        Boolean pesoEstimado = pesoEstimado(planeta.getMasaEstimada(), planeta.getRadioEstimado());
        Double factorMargen = factorMargen(planeta.getMasaEstimada(), planeta.getRadioEstimado(), tipo);
        Double distanciaAniosLuz = distanciaAniosLuz(estrella);
        return new Ficha(
                planeta.getNombre(),
                estrella == null ? null : estrella.getNombre(),
                tipo,
                Espacio.habitable(planeta.getEnergiaRecibida(), planeta.getRadio()),
                enZonaHabitable,
                edadEnElPlaneta(viajero.diasVividos(), planeta.getPeriodoOrbital()),
                gravedad,
                peso,
                pesoEstimado,
                pesoMinimo(peso, factorMargen),
                pesoMaximo(peso, factorMargen),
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

    // Solo hay margen en el caso que el modelo ha aprendido: masa sacada de un radio medido.
    // Si lo estimado es el radio (sacado de la masa, como en 51 Peg b), el error es otro y el modelo no lo sabe
    private Double factorMargen(Boolean masaEstimada, Boolean radioEstimado, TipoPlaneta tipo) {
        if (!Boolean.TRUE.equals(masaEstimada) || !Boolean.FALSE.equals(radioEstimado)) {
            return null;
        }
        return modeloMasaRadio.factorMargen(tipo);
    }

    private Double pesoMinimo(Double peso, Double factorMargen) {
        if (peso == null || factorMargen == null) {
            return null;
        }
        return peso / factorMargen;
    }

    private Double pesoMaximo(Double peso, Double factorMargen) {
        if (peso == null || factorMargen == null) {
            return null;
        }
        return peso * factorMargen;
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
