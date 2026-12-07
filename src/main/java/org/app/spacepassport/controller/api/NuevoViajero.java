package org.app.spacepassport.controller.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record NuevoViajero(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento tiene que ser anterior a hoy") LocalDate fechaNacimiento,
        @NotNull(message = "El peso es obligatorio")
        @Positive(message = "El peso debe ser mayor que 0") Double peso) {
}
