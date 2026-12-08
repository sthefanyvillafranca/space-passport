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

    // La consulta va como variable de la URI para que se codifique entera (espacios, comillas, %)
    public List<PlanetaNasa> consultar(String consultaAdql) {
        try {
            PlanetaNasa[] filas = restClient.get()
                    .uri("?query={consulta}&format=json", consultaAdql)
                    .retrieve()
                    .body(PlanetaNasa[].class);
            return filas == null ? List.of() : List.of(filas);
        } catch (RestClientException e) {
            throw new ServicioExternoException("No se ha podido consultar la NASA. Inténtalo de nuevo en un momento", e);
        }
    }

    public List<EstadisticaDescubrimientos> consultarEstadisticas(String consultaAdql) {
        try {
            EstadisticaDescubrimientos[] filas = restClient.get()
                    .uri("?query={consulta}&format=json", consultaAdql)
                    .retrieve()
                    .body(EstadisticaDescubrimientos[].class);
            return filas == null ? List.of() : List.of(filas);
        } catch (RestClientException e) {
            throw new ServicioExternoException("No se han podido consultar las estadísticas de la NASA", e);
        }
    }
}
