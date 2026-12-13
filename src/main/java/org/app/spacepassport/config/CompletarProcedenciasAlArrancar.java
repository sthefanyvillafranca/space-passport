package org.app.spacepassport.config;

import org.app.spacepassport.service.ImportacionNasaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Al arrancar, completa con la NASA los planetas guardados sin saber si su masa es un mínimo o un límite.
// En segundo plano: la aplicación no espera a la NASA, y sin conexión arranca igual (lo intentará la próxima vez).
// Hacerlo al abrir cada tarjeta haría esperar hasta 40 s por tarjeta cuando no hay red
@Component
public class CompletarProcedenciasAlArrancar {

    private static final Logger LOGGER = LoggerFactory.getLogger(CompletarProcedenciasAlArrancar.class);

    private final ImportacionNasaService importacionNasaService;

    public CompletarProcedenciasAlArrancar(ImportacionNasaService importacionNasaService) {
        this.importacionNasaService = importacionNasaService;
    }

    // Después de DatosIniciales: ApplicationReadyEvent llega cuando ya han terminado los CommandLineRunner
    @EventListener(ApplicationReadyEvent.class)
    public void alArrancar() {
        Thread hilo = new Thread(this::completar, "completar-procedencias");
        // Un hilo daemon no impide que la aplicación se pare
        hilo.setDaemon(true);
        hilo.start();
    }

    void completar() {
        int completados;

        try {
            completados = importacionNasaService.completarProcedencias();
            if (completados > 0) {
                LOGGER.info("Procedencia de la NASA completada en {} planetas", completados);
            }
        } catch (RuntimeException error) {
            LOGGER.warn("No se ha podido completar la procedencia de los planetas: {}", error.getMessage());
        }
    }
}
