package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.service.EstrellaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EstrellaServiceImpl implements EstrellaService {

    private final EstrellaRepository estrellaRepository;
    private final PlanetaRepository planetaRepository;

    public EstrellaServiceImpl(EstrellaRepository estrellaRepository, PlanetaRepository planetaRepository) {
        this.estrellaRepository = estrellaRepository;
        this.planetaRepository = planetaRepository;
    }

    @Override
    public List<Estrella> obtenerTodas() {
        return estrellaRepository.findAllByOrderByNombreAsc();
    }

    @Override
    public Estrella obtenerPorId(Long id) {
        return estrellaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la estrella con id " + id));
    }

    @Override
    @Transactional
    public Estrella crear(Estrella estrella) {
        if (estrellaRepository.existsByNombreIgnoreCase(estrella.getNombre())) {
            throw new NombreDuplicadoException("Ya existe una estrella llamada " + estrella.getNombre());
        }
        return estrellaRepository.save(estrella);
    }

    @Override
    @Transactional
    public Estrella actualizar(Long id, Estrella datos) {
        Estrella estrella = obtenerPorId(id);
        if (estrellaRepository.existsByNombreIgnoreCaseAndIdNot(datos.getNombre(), id)) {
            throw new NombreDuplicadoException("Ya existe una estrella llamada " + datos.getNombre());
        }
        estrella.setNombre(datos.getNombre());
        estrella.setTemperatura(datos.getTemperatura());
        estrella.setDistancia(datos.getDistancia());
        estrella.setAscensionRecta(datos.getAscensionRecta());
        estrella.setDeclinacion(datos.getDeclinacion());
        return estrellaRepository.save(estrella);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Estrella estrella = obtenerPorId(id);
        if (planetaRepository.existsByEstrellaId(id)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar " + estrella.getNombre() + " porque tiene planetas");
        }
        estrellaRepository.delete(estrella);
    }
}
