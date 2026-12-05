package org.app.spacepassport.controller.api;

import jakarta.validation.constraints.NotBlank;

public record ImportarPlaneta(@NotBlank(message = "Indica el nombre del planeta") String nombre) {
}
