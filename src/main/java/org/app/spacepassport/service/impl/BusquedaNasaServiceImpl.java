package org.app.spacepassport.service.impl;

import org.app.spacepassport.exception.ServicioExternoException;
import org.app.spacepassport.ficha.Espacio;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.CatalogoNasa;
import org.app.spacepassport.nasa.ClienteNasa;
import org.app.spacepassport.nasa.ConsultaNasa;
import org.app.spacepassport.nasa.Curiosidades;
import org.app.spacepassport.nasa.Descubierto;
import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.EstadisticaDescubrimientos;
import org.app.spacepassport.nasa.PlanetaNasa;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.repository.PlanetaRepository;
import org.app.spacepassport.service.BusquedaNasaService;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.random.RandomGenerator;

// Sin @Transactional: no tiene sentido ocupar una conexión a la base de datos mientras se espera a la NASA
@Service
public class BusquedaNasaServiceImpl implements BusquedaNasaService {

    private static final int MAXIMO_RESULTADOS = 15;
    // Los primeros exoplanetas confirmados, los de PSR B1257+12, se anunciaron en 1992
    private static final int PRIMER_ANIO_CON_DESCUBRIMIENTOS = 1992;

    private final ClienteNasa clienteNasa;
    private final CatalogoNasa catalogoNasa;
    private final PlanetaRepository planetaRepository;
    private final RandomGenerator azar;
    private final Clock reloj;

    public BusquedaNasaServiceImpl(ClienteNasa clienteNasa, CatalogoNasa catalogoNasa,
                                   PlanetaRepository planetaRepository, RandomGenerator azar, Clock reloj) {
        this.clienteNasa = clienteNasa;
        this.catalogoNasa = catalogoNasa;
        this.planetaRepository = planetaRepository;
        this.azar = azar;
        this.reloj = reloj;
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

    // Solo entre planetas con todos los datos, para que la tarjeta no salga con huecos
    @Override
    public ResultadoNasa aleatorio() {
        List<PlanetaNasa> candidatos = catalogoNasa.conFichaCompleta();
        if (candidatos.isEmpty()) {
            throw new ServicioExternoException("La NASA no ha devuelto ningún planeta para sortear", null);
        }
        return aResultado(candidatos.get(azar.nextInt(candidatos.size())));
    }

    // Los más cercanos primero; los que no tienen distancia, al final
    @Override
    public Descubrimientos descubiertosEn(int anio) {
        List<PlanetaNasa> descubiertos;
        Comparator<PlanetaNasa> porCercania;
        List<Descubierto> masCercanos;

        if (!puedeTenerDescubrimientos(anio)) {
            return new Descubrimientos(anio, 0, List.of());
        }
        descubiertos = catalogoNasa.descubiertosEn(anio);
        porCercania = Comparator
                .comparing(PlanetaNasa::distancia, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(PlanetaNasa::nombre);
        masCercanos = descubiertos.stream()
                .sorted(porCercania)
                .map(this::aDescubierto)
                .toList();
        return new Descubrimientos(anio, descubiertos.size(), masCercanos);
    }

    @Override
    public List<EstadisticaDescubrimientos> estadisticasDescubrimientos() {
        return catalogoNasa.estadisticasDescubrimientos();
    }

    private ResultadoNasa aResultado(PlanetaNasa planeta) {
        return new ResultadoNasa(planeta.nombre(), planeta.estrella(), planeta.anioDescubrimiento(),
                idEnElCatalogo(planeta.nombre()));
    }

    // CatalogoNasa guarda cada año pedido hasta reiniciar: un año imposible no llega a la NASA ni a la caché
    private boolean puedeTenerDescubrimientos(int anio) {
        return anio >= PRIMER_ANIO_CON_DESCUBRIMIENTOS && anio <= Year.now(reloj).getValue();
    }

    private Descubierto aDescubierto(PlanetaNasa planeta) {
        return new Descubierto(planeta.nombre(), planeta.estrella(), idEnElCatalogo(planeta.nombre()),
                Curiosidades.de(planeta), aniosLuz(planeta.distancia()), planeta.anioDescubrimiento(),
                planeta.radio(), planeta.masa(), planeta.periodoOrbital(), planeta.energiaRecibida(), planeta.metodo(),
                planeta.fechaDescubrimiento(), planeta.masaEstimada(), planeta.masaMinima(), planeta.masaMaxima(),
                planeta.radioEstimado(), planeta.radioMinimo());
    }

    private Double aniosLuz(Double parsecs) {
        if (parsecs == null) {
            return null;
        }
        return Espacio.aniosLuz(parsecs);
    }

    private Long idEnElCatalogo(String nombre) {
        return planetaRepository.findByNombreIgnoreCase(nombre)
                .map(Planeta::getId)
                .orElse(null);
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
