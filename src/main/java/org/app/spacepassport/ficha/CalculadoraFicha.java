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
        Double temperaturaEstrella = estrella == null ? null : estrella.getTemperatura();
        TipoPlaneta tipo = TipoPlaneta.segunRadio(planeta.getRadio());
        Double gravedad = gravedad(planeta.getMasa(), planeta.getRadio());
        Double peso = pesoEnElPlaneta(viajero.pesoKg(), gravedad);
        Boolean pesoEstimado = pesoEstimado(planeta.getMasaEstimada(), planeta.getRadioEstimado());
        Double factorMargen = factorMargen(planeta, tipo);
        Double distanciaAniosLuz = distanciaAniosLuz(estrella);
        return new Ficha(
                planeta.getNombre(),
                estrella == null ? null : estrella.getNombre(),
                tipo,
                Espacio.habitable(planeta.getEnergiaRecibida(), planeta.getRadio(), temperaturaEstrella),
                Espacio.enZonaHabitable(planeta.getEnergiaRecibida(), temperaturaEstrella),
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
    // Si lo estimado es el radio (sacado de la masa, como en 51 Peg b), el error es otro y el modelo no lo sabe.
    // Una masa mínima o un límite tampoco salen del radio; y si no se sabe qué es, mejor sin margen que con uno ajeno
    private Double factorMargen(Planeta planeta, TipoPlaneta tipo) {
        boolean masaSacadaDelRadio = Boolean.TRUE.equals(planeta.getMasaEstimada())
                && Boolean.FALSE.equals(planeta.getMasaMinima())
                && Boolean.FALSE.equals(planeta.getMasaMaxima());
        if (!masaSacadaDelRadio || !Boolean.FALSE.equals(planeta.getRadioEstimado())) {
            return null;
        }
        // La NASA solo saca del radio la masa de 5 gigantes (de 10,2 a 10,7 radios, dic 2026), al borde de su fórmula
        // neptuniana. A ese tamaño la masa medida suele ser 2,6 veces la de la fórmula, y el margen solo acierta la
        // mitad de las veces: mejor sin margen que con uno que no se cumple
        if (tipo == TipoPlaneta.GIGANTE_GASEOSO) {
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
