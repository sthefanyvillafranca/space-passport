package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.ficha.CalculadoraFicha;
import org.app.spacepassport.ficha.DatosViajero;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.SelloPasaporte;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.app.spacepassport.service.PasaporteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PasaporteServiceImpl implements PasaporteService {

    private final ViajeroRepository viajeroRepository;
    private final SelloRepository selloRepository;
    private final CalculadoraFicha calculadora;
    private final Clock reloj;

    public PasaporteServiceImpl(ViajeroRepository viajeroRepository, SelloRepository selloRepository,
                                CalculadoraFicha calculadora, Clock reloj) {
        this.viajeroRepository = viajeroRepository;
        this.selloRepository = selloRepository;
        this.calculadora = calculadora;
        this.reloj = reloj;
    }

    @Override
    public Pasaporte obtener(Long viajeroId) {
        Viajero viajero = viajeroRepository.findById(viajeroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el viajero con id " + viajeroId));
        LocalDate hoy = LocalDate.now(reloj);
        DatosViajero datos = DatosViajero.desdeFechaNacimiento(viajero.getFechaNacimiento(), hoy, viajero.getPeso());
        List<SelloPasaporte> sellos = selloRepository.findByViajeroIdOrderByFechaDescIdDesc(viajeroId).stream()
                .map(sello -> SelloPasaporte.desde(sello, calculadora.calcular(sello.getPlaneta(), datos)))
                .toList();
        return new Pasaporte(
                viajero.getId(),
                viajero.getNombre(),
                Period.between(viajero.getFechaNacimiento(), hoy).getYears(),
                viajero.getPeso(),
                sellos);
    }

    @Override
    @Transactional
    public Viajero emitir(String nombre, LocalDate fechaNacimiento, double peso) {
        return viajeroRepository.save(new Viajero(nombre, fechaNacimiento, peso));
    }

    @Override
    public List<Viajero> obtenerTitulares() {
        return viajeroRepository.findAllByOrderByNombreAsc();
    }
}
