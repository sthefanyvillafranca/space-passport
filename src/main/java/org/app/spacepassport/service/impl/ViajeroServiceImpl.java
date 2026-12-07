package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.repository.ViajeroRepository;
import org.app.spacepassport.service.ViajeroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ViajeroServiceImpl implements ViajeroService {

    private final ViajeroRepository viajeroRepository;
    private final SelloRepository selloRepository;

    public ViajeroServiceImpl(ViajeroRepository viajeroRepository, SelloRepository selloRepository) {
        this.viajeroRepository = viajeroRepository;
        this.selloRepository = selloRepository;
    }

    @Override
    public List<Viajero> obtenerTodos() {
        return viajeroRepository.findAllByOrderByNombreAsc();
    }

    @Override
    public Viajero obtenerPorId(Long id) {
        return viajeroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el viajero con id " + id));
    }

    @Override
    @Transactional
    public Viajero crear(String nombre, LocalDate fechaNacimiento, double peso) {
        return viajeroRepository.save(new Viajero(nombre, fechaNacimiento, peso));
    }

    @Override
    @Transactional
    public Viajero actualizar(Long id, String nombre, LocalDate fechaNacimiento, double peso) {
        Viajero viajero = obtenerPorId(id);
        viajero.setNombre(nombre);
        viajero.setFechaNacimiento(fechaNacimiento);
        viajero.setPeso(peso);
        return viajeroRepository.save(viajero);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Viajero viajero = obtenerPorId(id);
        selloRepository.deleteByViajeroId(id);
        viajeroRepository.delete(viajero);
    }
}
