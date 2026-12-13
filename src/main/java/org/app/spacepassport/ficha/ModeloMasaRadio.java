package org.app.spacepassport.ficha;

import org.app.spacepassport.prediccion.RegresionLineal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Qué hace: aprende una recta masa-radio por cada TipoPlaneta y cuánto se apartan de ella las masas reales.
// De dónde: datos/planetas-medidos.csv, los planetas de NASA Exoplanet Archive con masa y radio medidos.
// Adónde: CalculadoraFicha, que lo usa para el margen del peso cuando la masa sale de un radio medido.
// Por qué: casi la mitad de las masas de la NASA se calculan a partir del radio, y dos planetas del mismo
// radio pueden tener masas muy distintas. El margen dice cuánto puede fallar el peso que sale de ellas
public class ModeloMasaRadio {

    static final String DATOS = "datos/planetas-medidos.csv";

    private final Map<TipoPlaneta, RegresionLineal> rectas;

    private ModeloMasaRadio(Map<TipoPlaneta, RegresionLineal> rectas) {
        this.rectas = Map.copyOf(rectas);
    }

    // En log10: las masas van de 0,1 a miles de Tierras y sus errores son de "×3", no de "+5 kg".
    // Con logaritmos, multiplicar se vuelve sumar, y una recta log M = a + b·log R es M = 10^a · R^b
    public static ModeloMasaRadio entrenar(List<PlanetaMedido> medidos) {
        Map<TipoPlaneta, List<PlanetaMedido>> porTipo = medidos.stream()
                .collect(Collectors.groupingBy(planeta -> TipoPlaneta.segunRadio(planeta.radio()),
                        () -> new EnumMap<>(TipoPlaneta.class), Collectors.toList()));

        Map<TipoPlaneta, RegresionLineal> rectas = new EnumMap<>(TipoPlaneta.class);
        porTipo.forEach((tipo, planetas) -> rectas.put(tipo, ajustarRecta(planetas)));
        return new ModeloMasaRadio(rectas);
    }

    private static RegresionLineal ajustarRecta(List<PlanetaMedido> planetas) {
        double[] logaritmosRadios = planetas.stream().mapToDouble(planeta -> Math.log10(planeta.radio())).toArray();
        double[] logaritmosMasas = planetas.stream().mapToDouble(planeta -> Math.log10(planeta.masa())).toArray();
        return RegresionLineal.ajustar(logaritmosRadios, logaritmosMasas);
    }

    // Con la copia guardada en el proyecto: al arrancar no hace falta la NASA, y una demo sin red también tiene margen
    public static ModeloMasaRadio desdeDatosNasa() {
        InputStream datos;

        try {
            datos = ModeloMasaRadio.class.getClassLoader().getResourceAsStream(DATOS);
            if (datos == null) {
                throw new IllegalStateException("Falta " + DATOS + " en src/main/resources");
            }
            return entrenarYCerrar(datos);
        } catch (IOException e) {
            throw new UncheckedIOException("No se ha podido leer " + DATOS, e);
        }
    }

    private static ModeloMasaRadio entrenarYCerrar(InputStream datos) throws IOException {
        Throwable errorPrincipal = null;
        try {
            return entrenar(leer(datos));
        } catch (Throwable error) {
            errorPrincipal = error;
            throw error;
        } finally {
            try {
                datos.close();
            } catch (Throwable errorDeCierre) {
                if (errorPrincipal == null) {
                    throw errorDeCierre;
                }
                // Si falla el cierre, el fallo original conserva la prioridad.
                errorPrincipal.addSuppressed(errorDeCierre);
            }
        }
    }

    // ×/÷ cuánto puede apartarse la masa real de la que sale solo del radio; sigma está en log10, así que 10^sigma
    public Double factorMargen(TipoPlaneta tipo) {
        RegresionLineal recta = recta(tipo);
        return recta == null ? null : Math.pow(10, recta.sigma());
    }

    public RegresionLineal recta(TipoPlaneta tipo) {
        return tipo == null ? null : rectas.get(tipo);
    }

    // Cabecera "nombre,radio,masa"; los nombres de la NASA no llevan comas
    private static List<PlanetaMedido> leer(InputStream datos) throws IOException {
        List<PlanetaMedido> medidos = new ArrayList<>();
        BufferedReader lector = new BufferedReader(new InputStreamReader(datos, StandardCharsets.UTF_8));
        String linea;
        String[] campos;

        lector.readLine();
        while ((linea = lector.readLine()) != null) {
            if (linea.isBlank()) {
                continue;
            }
            campos = linea.split(",");
            if (campos.length != 3) {
                throw new IllegalStateException("Línea con " + campos.length + " campos en " + DATOS + ": " + linea);
            }
            medidos.add(new PlanetaMedido(campos[0], Double.parseDouble(campos[1]), Double.parseDouble(campos[2])));
        }
        return medidos;
    }
}
