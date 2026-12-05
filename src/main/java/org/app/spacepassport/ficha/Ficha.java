package org.app.spacepassport.ficha;

public record Ficha(
        String planeta,
        String estrella,
        TipoPlaneta tipo,
        // en la zona habitable y además rocoso
        Boolean habitable,
        Boolean enZonaHabitable,
        // años del planeta vividos
        Double edadEnElPlaneta,
        // veces la gravedad de la Tierra
        Double gravedad,
        // kg que marcaría una báscula en el planeta
        Double pesoEnElPlaneta,
        // true si la masa o el radio de la NASA son una estimación y no una medida
        Boolean pesoEstimado,
        Double distanciaAniosLuz,
        // años a la velocidad de la Voyager 1
        Double viajeEnAnios) {
}
