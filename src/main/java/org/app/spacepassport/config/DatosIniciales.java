package org.app.spacepassport.config;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Cada bloque solo se carga si su tabla está vacía; el sistema solar, si le falta algún planeta
@Component
public class DatosIniciales implements CommandLineRunner {

    // Datos de NASA Exoplanet Archive (tabla pscomppars), consultados el 2026-12-02 y el 2026-12-05
    private static final List<EstrellaInicial> ESTRELLAS_INICIALES = List.of(
            new EstrellaInicial("TRAPPIST-1", 2566.0, 12.42988881, 346.6263919, -5.0434618),
            new EstrellaInicial("Proxima Cen", 2900.0, 1.30119, 217.3934657, -62.6761821),
            new EstrellaInicial("Kepler-452", 5757.0, 551.727, 296.0037520, 44.2775861),
            new EstrellaInicial("51 Peg", 5761.0, 15.4614, 344.3675399, 20.7690958));

    private record EstrellaInicial(String nombre, double temperatura, double distancia,
                                   double ascensionRecta, double declinacion) {

        Estrella nuevaEntidad() {
            return new Estrella(nombre, temperatura, distancia, ascensionRecta, declinacion);
        }
    }

    private record Procedencia(String planeta, boolean masaEstimada, boolean masaMinima, boolean radioEstimado) {
    }

    // NASA pl_bmassprov y pl_rade_reflink, consultados el 2026-12-05
    private static final List<Procedencia> PROCEDENCIAS_INICIALES = List.of(
            // masa medida ("Mass"); radio de Agol et al. 2021
            new Procedencia("TRAPPIST-1 e", false, false, false),
            // masa mínima ("Msini"); radio calculado por la NASA
            new Procedencia("Proxima Cen b", true, true, true),
            // masa sacada del radio ("M-R relationship"); radio de Jenkins et al. 2015
            new Procedencia("Kepler-452 b", true, false, false),
            // masa medida ("Mass"); radio calculado por la NASA
            new Procedencia("51 Peg b", false, false, true));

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
        completarPosicionesIniciales();
        completarProcedenciasIniciales();
        cargarSistemaSolar();
        cargarViajeroDeEjemplo();
    }

    private void cargarEstrellasYPlanetas() {
        List<Estrella> estrellas;
        Estrella trappist1;
        Estrella proximaCen;
        Estrella kepler452;
        Estrella peg51;

        if (estrellaRepository.count() > 0) {
            return;
        }

        estrellas = estrellaRepository.saveAll(
                ESTRELLAS_INICIALES.stream().map(EstrellaInicial::nuevaEntidad).toList());
        trappist1 = estrellas.get(0);
        proximaCen = estrellas.get(1);
        kepler452 = estrellas.get(2);
        peg51 = estrellas.get(3);

        planetaRepository.saveAll(List.of(
                new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit", trappist1),
                new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity", proximaCen),
                new Planeta("Kepler-452 b", 1.63, 3.29, 384.843, 1.1, 2015, "Transit", kepler452),
                new Planeta("51 Peg b", 14.1, 193.87532827, 4.2307966, 506.1775, 1995, "Radial Velocity", peg51)
        ));
    }

    // Las bases de datos creadas antes de guardar la posición tienen estas estrellas sin ella
    private void completarPosicionesIniciales() {
        ESTRELLAS_INICIALES.forEach(conocida -> estrellaRepository.findByNombreIgnoreCase(conocida.nombre())
                .filter(estrella -> estrella.getAscensionRecta() == null || estrella.getDeclinacion() == null)
                .ifPresent(estrella -> {
                    estrella.setAscensionRecta(conocida.ascensionRecta());
                    estrella.setDeclinacion(conocida.declinacion());
                }));
    }

    // Solo los 4 planetas iniciales, también en bases de datos creadas antes de guardar la procedencia;
    // los importados de la NASA la reciben al volver a importarlos (ImportacionNasaServiceImpl)
    private void completarProcedenciasIniciales() {
        PROCEDENCIAS_INICIALES.forEach(conocida -> planetaRepository.findByNombreIgnoreCase(conocida.planeta())
                .ifPresent(planeta -> completarProcedencia(planeta, conocida)));
    }

    private void completarProcedencia(Planeta planeta, Procedencia conocida) {
        boolean mismaMasaQueLaNasa;
        boolean mismoRadioQueLaNasa;

        if (planeta.getMasaEstimada() == null || planeta.getRadioEstimado() == null) {
            planeta.setMasaEstimada(conocida.masaEstimada());
            planeta.setRadioEstimado(conocida.radioEstimado());
        }
        // Las bases de datos creadas antes de guardar mínimos y límites los reciben, pero solo si la masa o el radio
        // siguen siendo los de la NASA: si alguien cambió masaEstimada, el mínimo de la NASA ya no le corresponde.
        // Ninguno de los cuatro es un límite (pl_bmasselim y pl_radelim = 0, consultados el 2026-12-12)
        mismaMasaQueLaNasa = Boolean.valueOf(conocida.masaEstimada()).equals(planeta.getMasaEstimada());
        if (mismaMasaQueLaNasa && planeta.getMasaMinima() == null) {
            planeta.setMasaMinima(conocida.masaMinima());
        }
        if (mismaMasaQueLaNasa && planeta.getMasaMaxima() == null) {
            planeta.setMasaMaxima(false);
        }
        mismoRadioQueLaNasa = Boolean.valueOf(conocida.radioEstimado()).equals(planeta.getRadioEstimado());
        if (mismoRadioQueLaNasa && planeta.getRadioMinimo() == null) {
            planeta.setRadioMinimo(false);
        }
    }

    // El Sol y sus ocho planetas (SistemaSolar), también en bases de datos que ya tienen otros planetas.
    // Se añade el que falte (también si se borró: vuelve al arrancar); los que ya están no se tocan
    private void cargarSistemaSolar() {
        Estrella sol = estrellaRepository.findByNombreIgnoreCase(SistemaSolar.NOMBRE_DEL_SOL)
                .orElseGet(() -> estrellaRepository.save(SistemaSolar.sol()));
        SistemaSolar.PLANETAS.stream()
                .filter(solar -> planetaRepository.findByNombreIgnoreCase(solar.nombre()).isEmpty())
                .forEach(solar -> planetaRepository.save(SistemaSolar.nuevoPlaneta(solar, sol)));
    }

    // Viajera de la ficha de ejemplo de la propuesta: 20 años y 60 kg
    private void cargarViajeroDeEjemplo() {
        if (viajeroRepository.count() > 0) {
            return;
        }
        viajeroRepository.save(new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0));
    }
}
