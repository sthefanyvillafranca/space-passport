package org.app.spacepassport.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;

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
        @JsonProperty("discoverymethod") String metodo) {
}
