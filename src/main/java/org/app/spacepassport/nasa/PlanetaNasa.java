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
        @JsonProperty("pl_rade_reflink") String referenciaRadio) {

    // El único valor de pl_bmassprov que es una masa medida; los demás son un mínimo o una estimación
    private static final String MASA_MEDIDA = "Mass";
    // La NASA enlaza los radios que calcula ella misma como "Calculated Value" (refstr=CALCULATED_VALUE)
    private static final String RADIO_CALCULADO = "calculated";

    public Boolean masaEstimada() {
        if (procedenciaMasa == null) {
            return null;
        }
        return !MASA_MEDIDA.equals(procedenciaMasa);
    }

    public Boolean radioEstimado() {
        if (referenciaRadio == null) {
            return null;
        }
        return referenciaRadio.toLowerCase(Locale.ROOT).contains(RADIO_CALCULADO);
    }
}
