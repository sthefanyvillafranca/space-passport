package org.app.spacepassport.controller.api;

import jakarta.validation.Valid;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.service.ViajeroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/viajeros")
public class ViajeroApiController {

    private final ViajeroService viajeroService;

    public ViajeroApiController(ViajeroService viajeroService) {
        this.viajeroService = viajeroService;
    }

    @GetMapping("/{id}")
    public ViajeroResumen obtener(@PathVariable Long id) {
        return ViajeroResumen.desde(viajeroService.obtenerPorId(id));
    }

    // 201 con la cabecera Location apuntando a GET /api/viajeros/{id}
    @PostMapping
    public ResponseEntity<ViajeroResumen> crear(@Valid @RequestBody NuevoViajero nuevoViajero) {
        Viajero viajero = viajeroService.crear(
                nuevoViajero.nombre(), nuevoViajero.fechaNacimiento(), nuevoViajero.peso());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(viajero.getId()).toUri();
        return ResponseEntity.created(ubicacion).body(ViajeroResumen.desde(viajero));
    }
}
