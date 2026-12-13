package org.app.spacepassport.service.impl;

import org.app.spacepassport.ficha.CalculadoraFicha;
import org.app.spacepassport.ficha.DatosViajero;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Sello;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.PlanetaResumen;
import org.app.spacepassport.pasaporte.SelloPasaporte;
import org.app.spacepassport.pasaporte.VistaPrevia;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.ruta.CalculadoraRuta;
import org.app.spacepassport.ruta.Ruta;
import org.app.spacepassport.service.PasaporteService;
import org.app.spacepassport.service.PlanetaService;
import org.app.spacepassport.service.ViajeroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PasaporteServiceImpl implements PasaporteService {

    private final ViajeroService viajeroService;
    private final SelloRepository selloRepository;
    private final PlanetaService planetaService;
    private final CalculadoraFicha calculadora;
    private final CalculadoraRuta calculadoraRuta;
    private final Clock reloj;

    public PasaporteServiceImpl(ViajeroService viajeroService, SelloRepository selloRepository,
                                PlanetaService planetaService, CalculadoraFicha calculadora,
                                CalculadoraRuta calculadoraRuta, Clock reloj) {
        this.viajeroService = viajeroService;
        this.selloRepository = selloRepository;
        this.planetaService = planetaService;
        this.calculadora = calculadora;
        this.calculadoraRuta = calculadoraRuta;
        this.reloj = reloj;
    }

    @Override
    public Pasaporte obtener(Long viajeroId) {
        Viajero viajero = viajeroService.obtenerPorId(viajeroId);
        LocalDate hoy = LocalDate.now(reloj);
        DatosViajero datos = datosDe(viajero, hoy);
        List<SelloPasaporte> sellos = obtenerSellosEnOrden(viajeroId).stream()
                .map(sello -> SelloPasaporte.desde(sello, calculadora.calcular(sello.getPlaneta(), datos)))
                .toList();
        return new Pasaporte(
                viajero.getId(),
                viajero.getNombre(),
                Period.between(viajero.getFechaNacimiento(), hoy).getYears(),
                viajero.getFechaNacimiento().getYear(),
                viajero.getPeso(),
                sellos);
    }

    @Override
    public VistaPrevia vistaPrevia(Long viajeroId, Long planetaId) {
        DatosViajero datos = datosDe(viajeroService.obtenerPorId(viajeroId), LocalDate.now(reloj));
        Planeta planeta = planetaService.obtenerPorId(planetaId);
        return new VistaPrevia(PlanetaResumen.desde(planeta), calculadora.calcular(planeta, datos));
    }

    @Override
    public Ruta obtenerRuta(Long viajeroId) {
        List<Planeta> destinos;

        viajeroService.obtenerPorId(viajeroId);
        destinos = obtenerSellosEnOrden(viajeroId).stream()
                .map(Sello::getPlaneta)
                .toList();
        return calculadoraRuta.calcular(destinos);
    }

    private List<Sello> obtenerSellosEnOrden(Long viajeroId) {
        return selloRepository.findByViajeroIdOrderByFechaAscIdAsc(viajeroId);
    }

    private DatosViajero datosDe(Viajero viajero, LocalDate hoy) {
        return DatosViajero.desdeFechaNacimiento(viajero.getFechaNacimiento(), hoy, viajero.getPeso());
    }
}
