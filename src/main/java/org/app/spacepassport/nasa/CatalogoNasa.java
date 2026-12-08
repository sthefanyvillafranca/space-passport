package org.app.spacepassport.nasa;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;

// Listas de la NASA que cambian poco: se piden una vez y se guardan en memoria hasta reiniciar la aplicación
@Component
public class CatalogoNasa {

    private final ClienteNasa clienteNasa;

    public CatalogoNasa(ClienteNasa clienteNasa) {
        this.clienteNasa = clienteNasa;
    }

    // Unos 5.700 planetas, 400 KB y 2 segundos: sin guardarla, cada sorteo esperaría a la NASA
    @Cacheable(cacheNames = "exoplanetasConFichaCompleta", unless = "#result.isEmpty()")
    public List<PlanetaNasa> conFichaCompleta() {
        return clienteNasa.consultar(ConsultaNasa.conFichaCompleta());
    }

    @Cacheable(cacheNames = "exoplanetasPorAnio")
    public List<PlanetaNasa> descubiertosEn(int anio) {
        return clienteNasa.consultar(ConsultaNasa.descubiertosEn(anio));
    }

    @Cacheable(cacheNames = "estadisticasDescubrimientos")
    public List<EstadisticaDescubrimientos> estadisticasDescubrimientos() {
        return clienteNasa.consultarEstadisticas(ConsultaNasa.estadisticasDescubrimientos());
    }
}
