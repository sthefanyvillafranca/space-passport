package org.app.spacepassport.controller.api;

import jakarta.validation.Valid;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.service.ViajeroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/viajeros")
public class ViajeroApiController {

    private final ViajeroService viajeroService;

    public ViajeroApiController(ViajeroService viajeroService) {
        this.viajeroService = viajeroService;
    }

    @PostMapping
    public ResponseEntity<Viajero> crear(@Valid @RequestBody NuevoViajero nuevoViajero) {
        Viajero viajero = viajeroService.crear(
                nuevoViajero.nombre(), nuevoViajero.fechaNacimiento(), nuevoViajero.peso());
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(viajero.getId()).toUri();
        return ResponseEntity.created(ubicacion).body(viajero);
    }
}
