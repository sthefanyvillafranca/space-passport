package org.app.spacepassport.nasa;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EstadisticaDescubrimientos(
        @JsonProperty("disc_year") Integer anio,
        @JsonProperty("total") Long total) {
}
