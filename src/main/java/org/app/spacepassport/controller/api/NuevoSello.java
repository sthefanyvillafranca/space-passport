package org.app.spacepassport.controller.api;

import jakarta.validation.constraints.NotNull;

public record NuevoSello(@NotNull(message = "Elige un planeta") Long planetaId) {
}
