package org.app.spacepassport.controller.api;

import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.service.EstrellaService;
import org.app.spacepassport.service.PlanetaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/estrellas")
public class EstrellaApiController {

    private final EstrellaService estrellaService;
    private final PlanetaService planetaService;

    public EstrellaApiController(EstrellaService estrellaService, PlanetaService planetaService) {
        this.estrellaService = estrellaService;
        this.planetaService = planetaService;
    }

    @GetMapping
    public List<EstrellaResumen> listar() {
        return estrellaService.obtenerTodas().stream().map(EstrellaResumen::desde).toList();
    }

    @GetMapping("/{id}/planetas")
    public List<PlanetaCatalogoResumen> planetas(@PathVariable Long id) {
        return planetaService.obtenerPorEstrella(id).stream()
                .map(PlanetaCatalogoResumen::desde)
                .toList();
    }
}
