package org.app.spacepassport.ficha;

public record Ficha(
        String planeta,
        String estrella,
        TipoPlaneta tipo,
        // potencialmente habitable: en la zona habitable de su estrella (Kopparapu et al. 2014) y de tamaño rocoso.
        // No dice que tenga agua, aire ni vida: solo que podría
        Boolean habitable,
        Boolean enZonaHabitable,
        // por qué habitable es true, false o null: "DEMASIADA_ENERGIA", "DEMASIADO_GRANDE"…
        MotivoHabitable motivoHabitable,
        // los bordes de la zona habitable de su estrella; null si no se sabe su temperatura
        ZonaHabitable zonaHabitable,
        // años del planeta vividos
        Double edadEnElPlaneta,
        // veces la gravedad de la Tierra
        Double gravedad,
        // kg que marcaría una báscula en el planeta
        Double pesoEnElPlaneta,
        // true si la masa o el radio de la NASA no son una medida: una estimación, un mínimo o un límite
        Boolean pesoEstimado,
        // Solo si la masa sale de un radio medido: entre cuánto y cuánto suele estar el de verdad (ModeloMasaRadio).
        // pesoEnElPlaneta es el que sale de la masa de la NASA; el margen es ×/÷ un factor, por eso no es simétrico en kg
        Double pesoMinimo,
        Double pesoMaximo,
        Double distanciaAniosLuz,
        // años a la velocidad de la Voyager 1
        Double viajeEnAnios,
        // solo en los planetas del sistema solar; entonces distanciaAniosLuz y viajeEnAnios van en null
        DatosSistemaSolar sistemaSolar) {
}
