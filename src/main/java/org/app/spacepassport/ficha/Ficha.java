package org.app.spacepassport.ficha;

public record Ficha(
        String planeta,
        String estrella,
        TipoPlaneta tipo,
        Boolean habitable,
        // años del planeta vividos
        Double edadEnElPlaneta,
        // veces la gravedad de la Tierra
        Double gravedad,
        // kg que marcaría una báscula en el planeta
        Double pesoEnElPlaneta,
        Double distanciaAniosLuz,
        // años a la velocidad de la Voyager 1
        Double viajeEnAnios) {
}
