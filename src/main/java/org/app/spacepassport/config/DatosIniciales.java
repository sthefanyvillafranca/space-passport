package org.app.spacepassport.config;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Cada bloque solo se carga si su tabla está vacía
@Component
public class DatosIniciales implements CommandLineRunner {

    private final EstrellaRepository estrellaRepository;
    private final PlanetaRepository planetaRepository;
    private final ViajeroRepository viajeroRepository;

    public DatosIniciales(EstrellaRepository estrellaRepository, PlanetaRepository planetaRepository,
                          ViajeroRepository viajeroRepository) {
        this.estrellaRepository = estrellaRepository;
        this.planetaRepository = planetaRepository;
        this.viajeroRepository = viajeroRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        cargarEstrellasYPlanetas();
        cargarViajeroDeEjemplo();
    }

    // Datos de NASA Exoplanet Archive (tabla pscomppars), consultados el 2026-12-02
    private void cargarEstrellasYPlanetas() {
        if (estrellaRepository.count() > 0) {
            return;
        }

        Estrella trappist1 = new Estrella("TRAPPIST-1", 2566.0, 12.42988881);
        Estrella proximaCen = new Estrella("Proxima Cen", 2900.0, 1.30119);
        Estrella kepler452 = new Estrella("Kepler-452", 5757.0, 551.727);
        Estrella peg51 = new Estrella("51 Peg", 5761.0, 15.4614);
        estrellaRepository.saveAll(List.of(trappist1, proximaCen, kepler452, peg51));

        planetaRepository.saveAll(List.of(
                new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit", trappist1),
                new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity", proximaCen),
                new Planeta("Kepler-452 b", 1.63, 3.29, 384.843, 1.1, 2015, "Transit", kepler452),
                new Planeta("51 Peg b", 14.1, 193.87532827, 4.2307966, 506.1775, 1995, "Radial Velocity", peg51)
        ));
    }

    // Viajera de la ficha de ejemplo de la propuesta: 20 años y 60 kg
    private void cargarViajeroDeEjemplo() {
        if (viajeroRepository.count() > 0) {
            return;
        }
        viajeroRepository.save(new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0));
    }
}
