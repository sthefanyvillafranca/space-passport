package org.app.spacepassport.ficha;

import com.fasterxml.jackson.annotation.JsonValue;

public enum TipoPlaneta {

    ROCOSO("Rocoso"),
    SUBNEPTUNO("Subneptuno"),
    TIPO_NEPTUNO("Tipo Neptuno"),
    GIGANTE_GASEOSO("Gigante gaseoso");

    // Límites en radios terrestres:
    // - rocoso hasta 1,6: por encima, la mayoría no lo son (Rogers 2015, "Most 1.6 Earth-radius planets are not rocky")
    // - subneptuno hasta 3,5: "a 'sub-Neptune' as having a radius of 1.75–3.5 R⊕" (Fulton et al. 2017, sección 4.4)
    // - gigante desde 6: la clase "Jupiter-size" de Kepler va de 6 a 15 radios (Borucki et al. 2011)
    // Con los cortes de antes (4 y 10), Neptuno (3,88) salía subneptuno y Saturno (9,45), tipo Neptuno
    private static final double LIMITE_ROCOSO = 1.6;
    private static final double LIMITE_SUBNEPTUNO = 3.5;
    private static final double LIMITE_TIPO_NEPTUNO = 6.0;

    private final String nombre;

    TipoPlaneta(String nombre) {
        this.nombre = nombre;
    }

    // En el JSON de la API sale "Rocoso" en vez de "ROCOSO"
    @JsonValue
    public String getNombre() {
        return nombre;
    }

    public static TipoPlaneta segunRadio(Double radio) {
        if (radio == null) {
            return null;
        }
        if (radio < LIMITE_ROCOSO) {
            return ROCOSO;
        }
        if (radio < LIMITE_SUBNEPTUNO) {
            return SUBNEPTUNO;
        }
        if (radio < LIMITE_TIPO_NEPTUNO) {
            return TIPO_NEPTUNO;
        }
        return GIGANTE_GASEOSO;
    }
}
