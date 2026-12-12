package org.app.spacepassport.ficha;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.sistemasolar.Mision;
import org.app.spacepassport.sistemasolar.PlanetaSolar;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CalculadoraFicha {

    private final ModeloMasaRadio modeloMasaRadio;

    public CalculadoraFicha(ModeloMasaRadio modeloMasaRadio) {
        this.modeloMasaRadio = modeloMasaRadio;
    }

    // Cada valor queda en null si a la NASA le falta el dato que necesita.
    // Un planeta del sistema solar usa la misma física; solo cambia lo que significa otra cosa: la gravedad es la
    // medida (con el giro), y en vez de años luz y la Voyager en línea recta, la distancia a la Tierra y una misión real
    public Ficha calcular(Planeta planeta, DatosViajero viajero) {
        Estrella estrella = planeta.getEstrella();
        Optional<PlanetaSolar> solar = SistemaSolar.de(planeta);
        Double temperaturaEstrella = estrella == null ? null : estrella.getTemperatura();
        TipoPlaneta tipo = TipoPlaneta.segunRadio(planeta.getRadio());
        Double gravedad = solar.map(PlanetaSolar::gravedad).orElseGet(() -> gravedad(planeta.getMasa(), planeta.getRadio()));
        Double peso = pesoEnElPlaneta(viajero.pesoKg(), gravedad);
        Boolean pesoEstimado = pesoEstimado(planeta.getMasaEstimada(), planeta.getRadioEstimado());
        Double factorMargen = factorMargen(planeta, tipo);
        Double distanciaAniosLuz = solar.isPresent() ? null : distanciaAniosLuz(estrella);
        MotivoHabitable motivoHabitable =
                Espacio.motivoHabitable(planeta.getEnergiaRecibida(), planeta.getRadio(), temperaturaEstrella);
        return new Ficha(
                planeta.getNombre(),
                estrella == null ? null : estrella.getNombre(),
                tipo,
                motivoHabitable.habitable(),
                Espacio.enZonaHabitable(planeta.getEnergiaRecibida(), temperaturaEstrella),
                motivoHabitable,
                Espacio.zonaHabitable(temperaturaEstrella),
                edadEnElPlaneta(viajero.diasVividos(), planeta.getPeriodoOrbital()),
                gravedad,
                peso,
                pesoEstimado,
                pesoMinimo(peso, factorMargen),
                pesoMaximo(peso, factorMargen),
                distanciaAniosLuz,
                duracionViaje(distanciaAniosLuz),
                solar.map(this::datosSistemaSolar).orElse(null));
    }

    private DatosSistemaSolar datosSistemaSolar(PlanetaSolar solar) {
        Mision mision = solar.mision();
        return new DatosSistemaSolar(
                solar.esLaTierra(),
                solar.distanciaMinima(),
                solar.distanciaMaxima(),
                minutosLuz(solar.distanciaMinima()),
                minutosLuz(solar.distanciaMaxima()),
                mision == null ? null : mision.nombre(),
                mision == null ? null : mision.accion(),
                mision == null ? null : mision.salida().getYear(),
                mision == null ? null : mision.llegada().getYear(),
                mision == null ? null : mision.diasDeViaje(),
                solar.descubrimiento(),
                solar.habitado(),
                solar.notaHabitable());
    }

    private Double minutosLuz(Double millonesKm) {
        return millonesKm == null ? null : Espacio.minutosLuz(millonesKm * 1_000_000);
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
        // Con los gigantes desde 6 radios, el margen acierta en el 68 % de los gigantes medidos, como en los demás
        // tipos. Aunque en ellos la masa de la NASA se queda corta: la medida es de mediana 1,7 veces mayor (README)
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
