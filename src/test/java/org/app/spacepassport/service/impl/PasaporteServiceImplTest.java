package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.ficha.CalculadoraFicha;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Sello;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.SelloPasaporte;
import org.app.spacepassport.pasaporte.VistaPrevia;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.app.spacepassport.ruta.CalculadoraRuta;
import org.app.spacepassport.ruta.Ruta;
import org.app.spacepassport.service.PlanetaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasaporteServiceImplTest {

    // 20 años exactos después del nacimiento de la viajera
    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private ViajeroRepository viajeroRepository;

    @Mock
    private SelloRepository selloRepository;

    @Mock
    private PlanetaService planetaService;

    private PasaporteServiceImpl pasaporteService;

    @BeforeEach
    void crearServicio() {
        pasaporteService = new PasaporteServiceImpl(
                viajeroRepository, selloRepository, planetaService, new CalculadoraFicha(), new CalculadoraRuta(), RELOJ);
    }

    @Test
    void laRutaSigueElOrdenEnQueSeSellaron() {
        Viajero viajera = new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0);
        Planeta trappist1e = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit",
                new Estrella("TRAPPIST-1", 2566.0, 12.42988881, 346.6263919, -5.0434618));
        Planeta proximaCenB = new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity",
                new Estrella("Proxima Cen", 2900.0, 1.30119, 217.3934657, -62.6761821));
        when(viajeroRepository.findById(1L)).thenReturn(Optional.of(viajera));
        when(selloRepository.findByViajeroIdOrderByFechaAscIdAsc(1L)).thenReturn(List.of(
                new Sello(LocalDate.of(2026, 12, 1), viajera, trappist1e),
                new Sello(LocalDate.of(2026, 12, 3), viajera, proximaCenB)));

        Ruta ruta = pasaporteService.obtenerRuta(1L);

        assertEquals("TRAPPIST-1 e", ruta.tramos().get(0).destino());
        assertEquals("Proxima Cen b", ruta.tramos().get(1).destino());
        assertEquals(1, ruta.escalas());
    }

    @Test
    void laVistaPreviaCalculaLaFichaSinSellar() {
        Viajero viajera = new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0);
        Planeta trappist1e = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit",
                new Estrella("TRAPPIST-1", 2566.0, 12.42988881));
        when(viajeroRepository.findById(1L)).thenReturn(Optional.of(viajera));
        when(planetaService.obtenerPorId(7L)).thenReturn(trappist1e);

        VistaPrevia vistaPrevia = pasaporteService.vistaPrevia(1L, 7L);

        assertEquals("TRAPPIST-1 e", vistaPrevia.planeta().nombre());
        assertEquals(1197.34, vistaPrevia.ficha().edadEnElPlaneta(), 0.01);
        verify(selloRepository, never()).save(any());
    }

    @Test
    void elPasaporteCalculaLaFichaDeCadaSelloConLosDatosDelViajero() {
        Viajero viajera = new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0);
        viajera.setId(1L);
        Planeta trappist1e = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit",
                new Estrella("TRAPPIST-1", 2566.0, 12.42988881));
        Sello sello = new Sello(LocalDate.of(2025, 12, 31), viajera, trappist1e);
        when(viajeroRepository.findById(1L)).thenReturn(Optional.of(viajera));
        when(selloRepository.findByViajeroIdOrderByFechaAscIdAsc(1L)).thenReturn(List.of(sello));

        Pasaporte pasaporte = pasaporteService.obtener(1L);

        assertEquals("Viajera de ejemplo", pasaporte.viajero());
        assertEquals(20, pasaporte.edad());
        assertEquals(2006, pasaporte.anioNacimiento());
        assertEquals(1, pasaporte.sellos().size());
        SelloPasaporte selloPasaporte = pasaporte.sellos().get(0);
        assertEquals("TRAPPIST-1 e", selloPasaporte.planeta().nombre());
        assertEquals(1197.34, selloPasaporte.ficha().edadEnElPlaneta(), 0.01);
        assertEquals(49.05, selloPasaporte.ficha().pesoEnElPlaneta(), 0.01);
    }

    @Test
    void losSellosDelPasaporteSalenEnElOrdenDelViaje() {
        Viajero viajera = new Viajero("Viajera de ejemplo", LocalDate.of(2006, 1, 1), 60.0);
        Planeta trappist1e = new Planeta("TRAPPIST-1 e", 0.92, 0.692, 6.101013, 0.646, 2017, "Transit",
                new Estrella("TRAPPIST-1", 2566.0, 12.42988881));
        Planeta proximaCenB = new Planeta("Proxima Cen b", 1.02, 1.055, 11.18465, 0.641, 2016, "Radial Velocity",
                new Estrella("Proxima Cen", 2900.0, 1.30119));
        when(viajeroRepository.findById(1L)).thenReturn(Optional.of(viajera));
        when(selloRepository.findByViajeroIdOrderByFechaAscIdAsc(1L)).thenReturn(List.of(
                new Sello(LocalDate.of(2025, 12, 1), viajera, trappist1e),
                new Sello(LocalDate.of(2025, 12, 3), viajera, proximaCenB)));

        Pasaporte pasaporte = pasaporteService.obtener(1L);

        assertEquals(List.of("TRAPPIST-1 e", "Proxima Cen b"),
                pasaporte.sellos().stream().map(sello -> sello.planeta().nombre()).toList());
    }

    // Nacida el 20 de diciembre: el 1 de enero de 2026 aún no ha cumplido los 20
    @Test
    void elAnioDeNacimientoNoDependeDeSiYaHaCumplidoAnios() {
        Viajero nacidaEnDiciembre = new Viajero("Nacida en diciembre", LocalDate.of(2006, 12, 20), 60.0);
        when(viajeroRepository.findById(2L)).thenReturn(Optional.of(nacidaEnDiciembre));
        when(selloRepository.findByViajeroIdOrderByFechaAscIdAsc(2L)).thenReturn(List.of());

        Pasaporte pasaporte = pasaporteService.obtener(2L);

        assertEquals(19, pasaporte.edad());
        assertEquals(2006, pasaporte.anioNacimiento());
    }

    @Test
    void emitirGuardaUnViajeroConSusDatos() {
        when(viajeroRepository.save(any(Viajero.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Viajero viajero = pasaporteService.emitir("Viajera de prueba", LocalDate.of(2004, 3, 14), 58.0);

        assertEquals("Viajera de prueba", viajero.getNombre());
        assertEquals(LocalDate.of(2004, 3, 14), viajero.getFechaNacimiento());
        assertEquals(58.0, viajero.getPeso());
    }

    @Test
    void pasaporteDeViajeroInexistenteLanzaExcepcion() {
        when(viajeroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> pasaporteService.obtener(99L));
    }
}
