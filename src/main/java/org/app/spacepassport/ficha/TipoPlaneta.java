package org.app.spacepassport.ficha;

import com.fasterxml.jackson.annotation.JsonValue;

public enum TipoPlaneta {

    ROCOSO("Rocoso"),
    SUBNEPTUNO("Subneptuno"),
    TIPO_NEPTUNO("Tipo Neptuno"),
    GIGANTE_GASEOSO("Gigante gaseoso");

    // Límites en radios terrestres (criterio simplificado de la propuesta)
    private static final double LIMITE_ROCOSO = 1.6;
    private static final double LIMITE_SUBNEPTUNO = 4.0;
    private static final double LIMITE_TIPO_NEPTUNO = 10.0;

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
