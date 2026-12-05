package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.ConsultaNasa;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.service.ImportacionNasaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ImportacionNasaServiceImpl implements ImportacionNasaService {

    private static final int MAXIMO_RESULTADOS = 15;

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
    public List<ResultadoNasa> buscar(String texto) {
        String consulta = ConsultaNasa.buscarPorNombre(texto);
        String buscado = texto.trim().toUpperCase(Locale.ROOT);
        Comparator<PlanetaNasa> porRelevancia = Comparator
                .comparingInt((PlanetaNasa planeta) -> relevancia(planeta.nombre(), buscado))
                .thenComparing(PlanetaNasa::nombre);
        return clienteNasa.consultar(consulta).stream()
                .sorted(porRelevancia)
                .limit(MAXIMO_RESULTADOS)
                .map(this::aResultado)
                .toList();
    }

    @Override
    @Transactional
    public Planeta importar(String nombre) {
        String consulta = ConsultaNasa.obtenerPorNombreExacto(nombre);
        Optional<Planeta> existente = planetaRepository.findByNombreIgnoreCase(nombre.trim());
        if (existente.isPresent()) {
            return existente.get();
        }
        PlanetaNasa datos = clienteNasa.consultar(consulta).stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La NASA no tiene ningún planeta llamado " + nombre.trim()));
        return planetaRepository.save(new Planeta(
                datos.nombre(),
                datos.radio(),
                datos.masa(),
                datos.periodoOrbital(),
                datos.energiaRecibida(),
                datos.anioDescubrimiento(),
                datos.metodo(),
                estrellaDe(datos)));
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

    private ResultadoNasa aResultado(PlanetaNasa planeta) {
        Long planetaId = planetaRepository.findByNombreIgnoreCase(planeta.nombre())
                .map(Planeta::getId)
                .orElse(null);
        return new ResultadoNasa(planeta.nombre(), planeta.estrella(), planeta.anioDescubrimiento(), planetaId);
    }

    // 0: nombre exacto · 1: planeta de ese sistema ("Kepler-22" → "Kepler-22 b") · 2: empieza igual · 3: lo contiene
    private static int relevancia(String nombre, String buscado) {
        String nombreMayusculas = nombre.toUpperCase(Locale.ROOT);
        if (nombreMayusculas.equals(buscado)) {
            return 0;
        }
        if (nombreMayusculas.startsWith(buscado + " ")) {
            return 1;
        }
        if (nombreMayusculas.startsWith(buscado)) {
            return 2;
        }
        return 3;
    }
}
