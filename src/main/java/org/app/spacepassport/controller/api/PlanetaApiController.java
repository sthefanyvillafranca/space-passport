package org.app.spacepassport.controller.api;

import org.app.spacepassport.service.PlanetaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/planetas")
public class PlanetaApiController {

    private final PlanetaService planetaService;

    public PlanetaApiController(PlanetaService planetaService) {
        this.planetaService = planetaService;
    }

    @GetMapping
    public List<PlanetaCatalogoResumen> listar() {
        return planetaService.obtenerTodos().stream().map(PlanetaCatalogoResumen::desde).toList();
    }

    @GetMapping("/habitables")
    public List<PlanetaCatalogoResumen> habitables() {
        return planetaService.obtenerTodos().stream()
                .filter(PlanetaCatalogoResumen::esHabitable)
                .map(planeta -> PlanetaCatalogoResumen.desde(planeta, true))
                .toList();
    }
}
