package org.app.spacepassport.ficha;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record DatosViajero(double diasVividos, double pesoKg) {

    public static final double DIAS_POR_ANIO = 365.25;

    public DatosViajero {
        if (diasVividos < 0) {
            throw new IllegalArgumentException("Los días vividos no pueden ser negativos");
        }
        if (pesoKg <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que 0");
        }
    }

    public static DatosViajero desdeEdad(int anios, double pesoKg) {
        return new DatosViajero(anios * DIAS_POR_ANIO, pesoKg);
    }

    public static DatosViajero desdeFechaNacimiento(LocalDate fechaNacimiento, LocalDate hoy, double pesoKg) {
        return new DatosViajero(ChronoUnit.DAYS.between(fechaNacimiento, hoy), pesoKg);
    }
}
