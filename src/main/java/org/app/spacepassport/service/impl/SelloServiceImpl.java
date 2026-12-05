package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.model.Sello;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.app.spacepassport.service.PlanetaService;
import org.app.spacepassport.service.SelloService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class SelloServiceImpl implements SelloService {

    private final SelloRepository selloRepository;
    private final ViajeroRepository viajeroRepository;
    private final PlanetaService planetaService;
    private final Clock reloj;

    public SelloServiceImpl(SelloRepository selloRepository, ViajeroRepository viajeroRepository,
                            PlanetaService planetaService, Clock reloj) {
        this.selloRepository = selloRepository;
        this.viajeroRepository = viajeroRepository;
        this.planetaService = planetaService;
        this.reloj = reloj;
    }

    @Override
    @Transactional
    public Sello sellar(Long viajeroId, Long planetaId) {
        Viajero viajero = viajeroRepository.findById(viajeroId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el viajero con id " + viajeroId));
        Planeta planeta = planetaService.obtenerPorId(planetaId);
        if (selloRepository.existsByViajeroIdAndPlanetaId(viajeroId, planetaId)) {
            throw yaSellado(planeta);
        }
        return guardar(new Sello(LocalDate.now(reloj), viajero, planeta));
    }

    // Dos peticiones a la vez pueden pasar las dos la comprobación anterior: la restricción única de la tabla
    // rechaza el INSERT de la segunda. saveAndFlush garantiza que ese rechazo salte dentro de este método
    private Sello guardar(Sello sello) {
        try {
            return selloRepository.saveAndFlush(sello);
        } catch (DataIntegrityViolationException e) {
            throw yaSellado(sello.getPlaneta());
        }
    }

    private OperacionNoPermitidaException yaSellado(Planeta planeta) {
        return new OperacionNoPermitidaException(planeta.getNombre() + " ya está sellado en este pasaporte");
    }

    @Override
    @Transactional
    public void eliminar(Long viajeroId, Long selloId) {
        Sello sello = selloRepository.findByIdAndViajeroId(selloId, viajeroId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el sello " + selloId + " en el pasaporte del viajero " + viajeroId));
        selloRepository.delete(sello);
    }
}
