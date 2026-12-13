package org.app.spacepassport.nasa;

import org.app.spacepassport.exception.ServicioExternoException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class ClienteNasa {

    private final RestClient restClient;

    public ClienteNasa(RestClient clienteHttpNasa) {
        this.restClient = clienteHttpNasa;
    }

    public List<PlanetaNasa> consultar(String consultaAdql) {
        return pedirFilas(consultaAdql, PlanetaNasa[].class);
    }

    public List<EstadisticaDescubrimientos> consultarEstadisticas(String consultaAdql) {
        return pedirFilas(consultaAdql, EstadisticaDescubrimientos[].class);
    }

    // Las dos consultas solo cambian en el tipo de fila que devuelve la NASA: T es ese tipo.
    // La consulta va como variable de la URI para que se codifique entera (espacios, comillas, %)
    private <T> List<T> pedirFilas(String consultaAdql, Class<T[]> tipoFilas) {
        T[] filas;

        try {
            filas = restClient.get()
                    .uri("?query={consulta}&format=json", consultaAdql)
                    .retrieve()
                    .body(tipoFilas);
            return filas == null ? List.of() : List.of(filas);
        } catch (RestClientException e) {
            throw new ServicioExternoException("No se ha podido consultar la NASA. Inténtalo de nuevo en un momento", e);
        }
    }
}
