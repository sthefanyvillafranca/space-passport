package org.app.spacepassport.controller.api;

import org.app.spacepassport.nasa.EstadisticaDescubrimientos;
import org.app.spacepassport.service.BusquedaNasaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasApiController {

    private final BusquedaNasaService busquedaNasaService;

    public EstadisticasApiController(BusquedaNasaService busquedaNasaService) {
        this.busquedaNasaService = busquedaNasaService;
    }

    // Todos los planetas de la NASA, contados por año de descubrimiento: los datos del gráfico
    @GetMapping("/por-anio")
    public List<EstadisticaDescubrimientos> porAnio() {
        return busquedaNasaService.estadisticasDescubrimientos();
    }
}
