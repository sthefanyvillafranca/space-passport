package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.ficha.Espacio;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.repository.SelloRepository;
import org.app.spacepassport.service.EstrellaService;
import org.app.spacepassport.service.PlanetaService;
import org.app.spacepassport.sistemasolar.SistemaSolar;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class PlanetaServiceImpl implements PlanetaService {

    private final PlanetaRepository planetaRepository;
    private final EstrellaService estrellaService;
    private final SelloRepository selloRepository;

    public PlanetaServiceImpl(PlanetaRepository planetaRepository, EstrellaService estrellaService,
                              SelloRepository selloRepository) {
        this.planetaRepository = planetaRepository;
        this.estrellaService = estrellaService;
        this.selloRepository = selloRepository;
    }

    @Override
    public List<Planeta> obtenerTodos() {
        return planetaRepository.findAllByOrderByNombreAsc();
    }

    // Para elegir destino en el pasaporte: primero los del sistema solar, del más cercano al Sol al más lejano
    // (el orden de SistemaSolar.PLANETAS), y después los exoplanetas, que siguen por nombre porque sorted no
    // cambia el orden de los que empatan
    @Override
    public List<Planeta> obtenerConElSistemaSolarPrimero() {
        return obtenerTodos().stream()
                .sorted(Comparator.comparingInt(PlanetaServiceImpl::posicionDesdeElSol))
                .toList();
    }

    // De 0 (Mercurio) a 7 (Neptuno); un exoplaneta va detrás de todos ellos
    private static int posicionDesdeElSol(Planeta planeta) {
        return SistemaSolar.de(planeta)
                .map(SistemaSolar.PLANETAS::indexOf)
                .orElse(SistemaSolar.PLANETAS.size());
    }

    @Override
    public List<Planeta> obtenerPorEstrella(Long estrellaId) {
        estrellaService.obtenerPorId(estrellaId);
        return planetaRepository.findAllByEstrellaIdOrderByNombreAsc(estrellaId);
    }

    // Con la misma regla que la ficha del pasaporte
    @Override
    public List<Planeta> obtenerHabitables() {
        return obtenerTodos().stream()
                .filter(planeta -> Boolean.TRUE.equals(Espacio.habitable(planeta.getEnergiaRecibida(), planeta.getRadio(),
                        planeta.getEstrella().getTemperatura())))
                .toList();
    }

    @Override
    public Planeta obtenerPorId(Long id) {
        return planetaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el planeta con id " + id));
    }

    @Override
    @Transactional
    public Planeta crear(Planeta planeta, Long estrellaId) {
        if (planetaRepository.existsByNombreIgnoreCase(planeta.getNombre())) {
            throw new NombreDuplicadoException("Ya existe un planeta llamado " + planeta.getNombre());
        }
        planeta.setEstrella(estrellaService.obtenerPorId(estrellaId));
        return planetaRepository.save(planeta);
    }

    @Override
    @Transactional
    public Planeta actualizar(Long id, Planeta datos, Long estrellaId) {
        Planeta planeta = obtenerPorId(id);
        if (planetaRepository.existsByNombreIgnoreCaseAndIdNot(datos.getNombre(), id)) {
            throw new NombreDuplicadoException("Ya existe un planeta llamado " + datos.getNombre());
        }
        planeta.setNombre(datos.getNombre());
        olvidarProcedenciaSiCambia(planeta, datos);
        planeta.setRadio(datos.getRadio());
        planeta.setMasa(datos.getMasa());
        planeta.setPeriodoOrbital(datos.getPeriodoOrbital());
        planeta.setEnergiaRecibida(datos.getEnergiaRecibida());
        planeta.setAnioDescubrimiento(datos.getAnioDescubrimiento());
        planeta.setMetodo(datos.getMetodo());
        planeta.setEstrella(estrellaService.obtenerPorId(estrellaId));
        return planetaRepository.save(planeta);
    }

    // Si alguien escribe a mano la masa o el radio, ya no sabemos si el valor nuevo es medido o estimado
    private void olvidarProcedenciaSiCambia(Planeta planeta, Planeta datos) {
        if (!Objects.equals(planeta.getMasa(), datos.getMasa())) {
            planeta.setMasaEstimada(null);
            planeta.setMasaMinima(null);
            planeta.setMasaMaxima(null);
        }
        if (!Objects.equals(planeta.getRadio(), datos.getRadio())) {
            planeta.setRadioEstimado(null);
            planeta.setRadioMinimo(null);
        }
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Planeta planeta = obtenerPorId(id);
        if (selloRepository.existsByPlanetaId(id)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar " + planeta.getNombre() + " porque está sellado en algún pasaporte");
        }
        planetaRepository.delete(planeta);
    }
}
