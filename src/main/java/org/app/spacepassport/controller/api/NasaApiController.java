package org.app.spacepassport.controller.api;

import jakarta.validation.Valid;
import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.nasa.EstadisticaDescubrimientos;
import org.app.spacepassport.pasaporte.PlanetaResumen;
import org.app.spacepassport.service.BusquedaNasaService;
import org.app.spacepassport.service.ImportacionNasaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/nasa/planetas")
public class NasaApiController {

    private final BusquedaNasaService busquedaNasaService;
    private final ImportacionNasaService importacionNasaService;

    public NasaApiController(BusquedaNasaService busquedaNasaService, ImportacionNasaService importacionNasaService) {
        this.busquedaNasaService = busquedaNasaService;
        this.importacionNasaService = importacionNasaService;
    }

    @GetMapping
    public List<ResultadoNasa> buscar(@RequestParam String nombre) {
        return busquedaNasaService.buscar(nombre);
    }

    @GetMapping("/aleatorio")
    public ResultadoNasa aleatorio() {
        return busquedaNasaService.aleatorio();
    }

    @GetMapping("/descubiertos/{anio}")
    public Descubrimientos descubiertosEn(@PathVariable int anio) {
        return busquedaNasaService.descubiertosEn(anio);
    }

    @GetMapping("/estadisticas/descubrimientos")
    public List<EstadisticaDescubrimientos> estadisticasDescubrimientos() {
        return busquedaNasaService.estadisticasDescubrimientos();
    }

    // Si el planeta ya estaba en el catálogo, devuelve el que había en vez de duplicarlo
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlanetaResumen importar(@Valid @RequestBody ImportarPlaneta peticion) {
        return PlanetaResumen.desde(importacionNasaService.importar(peticion.nombre()));
    }
}
