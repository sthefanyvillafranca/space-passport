package org.app.spacepassport.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Locale;

// Una fila de la tabla pscomppars de NASA Exoplanet Archive; los campos que no se piden llegan como null
public record PlanetaNasa(
        @JsonProperty("pl_name") String nombre,
        @JsonProperty("hostname") String estrella,
        @JsonProperty("pl_rade") Double radio,
        @JsonProperty("pl_bmasse") Double masa,
        @JsonProperty("pl_orbper") Double periodoOrbital,
        @JsonProperty("pl_insol") Double energiaRecibida,
        @JsonProperty("st_teff") Double temperaturaEstrella,
        @JsonProperty("sy_dist") Double distancia,
        @JsonProperty("ra") Double ascensionRecta,
        @JsonProperty("dec") Double declinacion,
        @JsonProperty("disc_year") Integer anioDescubrimiento,
        @JsonProperty("disc_pubdate") String fechaDescubrimiento,
        @JsonProperty("discoverymethod") String metodo,
        // "Mass", "Msini", "Msin(i)/sin(i)" o "M-R relationship"
        @JsonProperty("pl_bmassprov") String procedenciaMasa,
        // un enlace HTML al artículo del que sale el radio
        @JsonProperty("pl_rade_reflink") String referenciaRadio,
        // 1 si pl_bmasse es un límite superior (la masa es como mucho esa), -1 si es inferior (como poco esa),
        // 0 si es un valor central. En dic 2026, 224 masas "Mass" son límites superiores y 11 inferiores
        @JsonProperty("pl_bmasselim") Integer limiteMasa,
        // Lo mismo para pl_rade. En dic 2026 hay 5 límites, todos inferiores
        @JsonProperty("pl_radelim") Integer limiteRadio) {

    // El único valor de pl_bmassprov que es una masa medida; los demás son un mínimo o una estimación
    private static final String MASA_MEDIDA = "Mass";
    // La velocidad radial solo da masa × sen(inclinación): un mínimo, la masa real es igual o mayor
    private static final String MASA_MINIMA = "Msini";
    // El mínimo dividido entre sen(inclinación). En 13 de los 15 planetas que lo tienen (dic 2026) esa
    // inclinación no lleva error, no está medida: en 11 es 90° justos y en los otros dos 89° y 86°, así que
    // el resultado es el mismo mínimo o casi (sen 86° = 0,998). Por eso cuenta como mínimo
    private static final String MASA_MINIMA_ENTRE_SENO = "Msin(i)/sin(i)";
    // La NASA enlaza los radios que calcula ella misma como "Calculated Value" (refstr=CALCULATED_VALUE)
    private static final String RADIO_CALCULADO = "calculated";
    private static final int LIMITE_SUPERIOR = 1;
    private static final int LIMITE_INFERIOR = -1;

    // Sin los límites: para los datos de las pruebas, que se escribieron antes de pedirlos. Sin límite = valor central
    public PlanetaNasa(String nombre, String estrella, Double radio, Double masa, Double periodoOrbital,
                       Double energiaRecibida, Double temperaturaEstrella, Double distancia, Double ascensionRecta,
                       Double declinacion, Integer anioDescubrimiento, String fechaDescubrimiento, String metodo,
                       String procedenciaMasa, String referenciaRadio) {
        this(nombre, estrella, radio, masa, periodoOrbital, energiaRecibida, temperaturaEstrella, distancia,
                ascensionRecta, declinacion, anioDescubrimiento, fechaDescubrimiento, metodo, procedenciaMasa,
                referenciaRadio, null, null);
    }

    // Estimada = no es un valor medido: sale del radio, es un mínimo o es un límite
    public Boolean masaEstimada() {
        if (procedenciaMasa == null) {
            return null;
        }
        return !MASA_MEDIDA.equals(procedenciaMasa) || esLimite(limiteMasa);
    }

    // La masa real es igual o mayor: un Msini o un límite inferior
    public Boolean masaMinima() {
        boolean minimoPorElMetodo;

        if (procedenciaMasa == null) {
            return null;
        }
        minimoPorElMetodo = MASA_MINIMA.equals(procedenciaMasa) || MASA_MINIMA_ENTRE_SENO.equals(procedenciaMasa);
        return (minimoPorElMetodo || es(limiteMasa, LIMITE_INFERIOR)) && !es(limiteMasa, LIMITE_SUPERIOR);
    }

    // La masa real es igual o menor: un límite superior. Gana a "mínima" en el único caso con los dos
    // (Kepler-129 b, un Msini que es límite superior); como transita, sen(inclinación) ≈ 1 y el máximo vale
    public Boolean masaMaxima() {
        if (procedenciaMasa == null) {
            return null;
        }
        return es(limiteMasa, LIMITE_SUPERIOR);
    }

    // Estimado = no es un valor medido: lo calculó la NASA o es un límite
    public Boolean radioEstimado() {
        if (referenciaRadio == null) {
            return null;
        }
        return referenciaRadio.toLowerCase(Locale.ROOT).contains(RADIO_CALCULADO) || esLimite(limiteRadio);
    }

    // El radio real es igual o mayor
    public Boolean radioMinimo() {
        if (referenciaRadio == null) {
            return null;
        }
        return es(limiteRadio, LIMITE_INFERIOR);
    }

    private static boolean esLimite(Integer limite) {
        return limite != null && limite != 0;
    }

    private static boolean es(Integer limite, int valor) {
        return limite != null && limite == valor;
    }
}
