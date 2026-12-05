package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.ConsultaNasa;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.service.ImportacionNasaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ImportacionNasaServiceImpl implements ImportacionNasaService {

    private final ClienteNasa clienteNasa;
    private final PlanetaRepository planetaRepository;
    private final EstrellaRepository estrellaRepository;

    public ImportacionNasaServiceImpl(ClienteNasa clienteNasa, PlanetaRepository planetaRepository,
                                      EstrellaRepository estrellaRepository) {
        this.clienteNasa = clienteNasa;
        this.planetaRepository = planetaRepository;
        this.estrellaRepository = estrellaRepository;
    }

    @Override
    @Transactional
    public Planeta importar(String nombre) {
        String consulta = ConsultaNasa.obtenerPorNombreExacto(nombre);
        Optional<Planeta> existente = planetaRepository.findByNombreIgnoreCase(nombre.trim());
        if (existente.isPresent()) {
            return completarProcedencia(existente.get(), consulta);
        }
        PlanetaNasa datos = clienteNasa.consultar(consulta).stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La NASA no tiene ningún planeta llamado " + nombre.trim()));
        return planetaRepository.save(planetaDe(datos));
    }

    private Planeta planetaDe(PlanetaNasa datos) {
        Planeta planeta = new Planeta(
                datos.nombre(),
                datos.radio(),
                datos.masa(),
                datos.periodoOrbital(),
                datos.energiaRecibida(),
                datos.anioDescubrimiento(),
                datos.metodo(),
                estrellaDe(datos));
        return copiarProcedencia(planeta, datos);
    }

    // Un planeta importado antes de guardar si su masa y su radio son medidos o estimados lo recibe ahora.
    // Basta con conocer uno: hay planetas sin masa o sin radio en la NASA y no se le vuelve a preguntar cada vez
    private Planeta completarProcedencia(Planeta planeta, String consulta) {
        if (planeta.getMasaEstimada() != null || planeta.getRadioEstimado() != null) {
            return planeta;
        }
        return clienteNasa.consultar(consulta).stream()
                .findFirst()
                .map(datos -> copiarProcedencia(planeta, datos))
                .orElse(planeta);
    }

    private Planeta copiarProcedencia(Planeta planeta, PlanetaNasa datos) {
        planeta.setMasaEstimada(datos.masaEstimada());
        planeta.setRadioEstimado(datos.radioEstimado());
        return planeta;
    }

    // Reutiliza la estrella si ya está en el catálogo (varios planetas comparten estrella)
    private Estrella estrellaDe(PlanetaNasa datos) {
        return estrellaRepository.findByNombreIgnoreCase(datos.estrella())
                .map(estrella -> completarPosicion(estrella, datos))
                .orElseGet(() -> estrellaRepository.save(new Estrella(
                        datos.estrella(), datos.temperaturaEstrella(), datos.distancia(),
                        datos.ascensionRecta(), datos.declinacion())));
    }

    // Una estrella creada a mano o antes de guardar posiciones recibe la de la NASA
    private Estrella completarPosicion(Estrella estrella, PlanetaNasa datos) {
        if (estrella.getAscensionRecta() == null || estrella.getDeclinacion() == null) {
            estrella.setAscensionRecta(datos.ascensionRecta());
            estrella.setDeclinacion(datos.declinacion());
        }
        return estrella;
    }
}
