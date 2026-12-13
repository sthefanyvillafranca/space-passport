package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.BusquedaNoValidaException;
import org.app.spacepassport.exception.RecursoNoEncontradoException;
import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.ConsultaNasa;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.repository.EstrellaRepository;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.service.ImportacionNasaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;

// Sin @Transactional: no tiene sentido ocupar una conexión a la base de datos mientras se espera a la NASA.
// Solo el guardado, que ocurre después de recibir su respuesta, va dentro de una transacción
@Service
public class ImportacionNasaServiceImpl implements ImportacionNasaService {

    private final ClienteNasa clienteNasa;
    private final PlanetaRepository planetaRepository;
    private final EstrellaRepository estrellaRepository;
    private final TransactionTemplate transaccion;

    public ImportacionNasaServiceImpl(ClienteNasa clienteNasa, PlanetaRepository planetaRepository,
                                      EstrellaRepository estrellaRepository,
                                      PlatformTransactionManager gestorTransacciones) {
        this.clienteNasa = clienteNasa;
        this.planetaRepository = planetaRepository;
        this.estrellaRepository = estrellaRepository;
        this.transaccion = new TransactionTemplate(gestorTransacciones);
    }

    @Override
    public Planeta importar(String nombre) {
        // Primero el catálogo: "Júpiter" está en él (SistemaSolar), pero su tilde no pasa la validación de la NASA
        Optional<Planeta> existente = planetaRepository.findByNombreIgnoreCase(nombre == null ? "" : nombre.trim());
        String consulta;
        PlanetaNasa datos;

        if (existente.isPresent() && procedenciaCompleta(existente.get())) {
            return existente.get();
        }
        consulta = ConsultaNasa.obtenerPorNombreExacto(nombre);
        if (existente.isPresent()) {
            return completarProcedencia(existente.get(), consulta);
        }
        datos = clienteNasa.consultar(consulta).stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La NASA no tiene ningún planeta llamado " + nombre.trim()));
        return guardarSinDuplicar(datos);
    }

    // Los planetas guardados antes de leer los mínimos y los límites de la NASA no los tienen, y su tarjeta los
    // enseñaría como medidas (Kepler-22 b, "113 kg" en vez de "≤ 113 kg"). Se completan uno a uno.
    // Si la NASA no responde, se para: el resto se intenta la próxima vez. Un nombre que la NASA no acepta
    // (un planeta creado a mano, con tildes) se salta
    @Override
    public int completarProcedencias() {
        int completados = 0;
        String consulta;

        for (Planeta planeta : planetaRepository.findAll()) {
            if (procedenciaCompleta(planeta)) {
                continue;
            }
            try {
                consulta = ConsultaNasa.obtenerPorNombreExacto(planeta.getNombre());
            } catch (BusquedaNoValidaException e) {
                continue;
            }
            try {
                if (procedenciaCompleta(completarProcedencia(planeta, consulta))) {
                    completados++;
                }
            } catch (ServicioExternoException e) {
                break;
            }
        }
        return completados;
    }

    // Dos peticiones a la vez pueden no encontrar el planeta las dos: la restricción única de la tabla rechaza
    // el INSERT de la segunda. Si lo repetido era el planeta, se devuelve el que ya se guardó; si era la estrella
    // (otro planeta del mismo sistema), el segundo intento ya la encuentra y la reutiliza
    private Planeta guardarSinDuplicar(PlanetaNasa datos) {
        try {
            return guardar(datos);
        } catch (DataIntegrityViolationException e) {
            return planetaRepository.findByNombreIgnoreCase(datos.nombre())
                    .orElseGet(() -> guardar(datos));
        }
    }

    // La estrella y el planeta se guardan juntos o no se guarda ninguno
    private Planeta guardar(PlanetaNasa datos) {
        return transaccion.execute(estado -> planetaRepository.save(planetaDe(datos)));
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
    // Basta con conocer uno: hay planetas sin masa o sin radio en la NASA y no se le vuelve a preguntar cada vez.
    // Fuera de una transacción los cambios no se guardan solos: hay que llamar a save
    private Planeta completarProcedencia(Planeta planeta, String consulta) {
        if (procedenciaCompleta(planeta)) {
            return planeta;
        }
        return clienteNasa.consultar(consulta).stream()
                .findFirst()
                .map(datos -> planetaRepository.save(copiarProcedencia(planeta, datos)))
                .orElse(planeta);
    }

    // Los importados antes de guardar los mínimos y los límites saben si la masa o el radio son medidos, pero no
    // si son un límite: hasta entonces un límite contaba como medida. Se le pregunta a la NASA una vez más
    private boolean procedenciaCompleta(Planeta planeta) {
        boolean sinProcedencia = planeta.getMasaEstimada() == null && planeta.getRadioEstimado() == null;
        boolean masaAMedias = planeta.getMasaEstimada() != null
                && (planeta.getMasaMinima() == null || planeta.getMasaMaxima() == null);
        boolean radioAMedias = planeta.getRadioEstimado() != null && planeta.getRadioMinimo() == null;
        return !sinProcedencia && !masaAMedias && !radioAMedias;
    }

    private Planeta copiarProcedencia(Planeta planeta, PlanetaNasa datos) {
        planeta.setMasaEstimada(datos.masaEstimada());
        planeta.setMasaMinima(datos.masaMinima());
        planeta.setMasaMaxima(datos.masaMaxima());
        planeta.setRadioEstimado(datos.radioEstimado());
        planeta.setRadioMinimo(datos.radioMinimo());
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
