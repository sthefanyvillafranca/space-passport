package org.app.spacepassport.config;

import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatosInicialesTest {

    @Mock
    private EstrellaRepository estrellaRepository;

    @Mock
    private PlanetaRepository planetaRepository;

    @Mock
    private ViajeroRepository viajeroRepository;

    private DatosIniciales datosIniciales;

    @BeforeEach
    void crearCargador() {
        datosIniciales = new DatosIniciales(estrellaRepository, planetaRepository, viajeroRepository);
    }

    @Test
    void losPlanetasInicialesSeCreanConLaProcedenciaDeLaNasa() {
        List<Planeta> guardados = new ArrayList<>();
        when(estrellaRepository.count()).thenReturn(0L);
        when(estrellaRepository.saveAll(anyList())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(estrellaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(planetaRepository.saveAll(anyList()))
                .thenAnswer(invocacion -> guardar(guardados, invocacion.getArgument(0)));
        when(planetaRepository.findByNombreIgnoreCase(anyString()))
                .thenAnswer(invocacion -> buscar(guardados, invocacion.getArgument(0)));
        when(viajeroRepository.count()).thenReturn(1L);

        datosIniciales.run();

        Planeta kepler452b = buscar(guardados, "Kepler-452 b").orElseThrow();
        Planeta peg51b = buscar(guardados, "51 Peg b").orElseThrow();
        assertTrue(kepler452b.getMasaEstimada());
        assertFalse(kepler452b.getRadioEstimado());
        assertFalse(peg51b.getMasaEstimada());
        assertTrue(peg51b.getRadioEstimado());
    }

    // Una base de datos creada antes de guardar la procedencia tiene los planetas iniciales sin ella
    @Test
    void unPlanetaInicialSinProcedenciaLaRecibeAlArrancar() {
        Planeta proximaCenB = new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity", null);
        prepararBaseDeDatosExistente(proximaCenB);

        datosIniciales.run();

        assertTrue(proximaCenB.getMasaEstimada());
        assertTrue(proximaCenB.getMasaMinima());
        assertTrue(proximaCenB.getRadioEstimado());
    }

    // Una base de datos creada antes de guardar masaMinima tiene el resto de la procedencia, pero no eso
    @Test
    void unPlanetaInicialSinSaberSiSuMasaEsMinimaLoRecibeAlArrancar() {
        Planeta proximaCenB = new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity", null);
        proximaCenB.setMasaEstimada(true);
        proximaCenB.setRadioEstimado(true);
        prepararBaseDeDatosExistente(proximaCenB);

        datosIniciales.run();

        assertTrue(proximaCenB.getMasaMinima());
    }

    @Test
    void unPlanetaInicialQueYaTieneProcedenciaNoSeToca() {
        Planeta proximaCenB = new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity", null);
        proximaCenB.setMasaEstimada(false);
        proximaCenB.setRadioEstimado(false);
        prepararBaseDeDatosExistente(proximaCenB);

        datosIniciales.run();

        assertFalse(proximaCenB.getMasaEstimada());
        assertFalse(proximaCenB.getRadioEstimado());
        // Su masa ya no es la de la NASA: el mínimo de la NASA no le corresponde
        assertNull(proximaCenB.getMasaMinima());
    }

    private void prepararBaseDeDatosExistente(Planeta proximaCenB) {
        when(estrellaRepository.count()).thenReturn(4L);
        when(estrellaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(planetaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(planetaRepository.findByNombreIgnoreCase("Proxima Cen b")).thenReturn(Optional.of(proximaCenB));
        when(viajeroRepository.count()).thenReturn(1L);
    }

    private static List<Planeta> guardar(List<Planeta> guardados, List<Planeta> nuevos) {
        guardados.addAll(nuevos);
        return nuevos;
    }

    private static Optional<Planeta> buscar(List<Planeta> planetas, String nombre) {
        return planetas.stream()
                .filter(planeta -> planeta.getNombre().equals(nombre))
                .findFirst();
    }
}
