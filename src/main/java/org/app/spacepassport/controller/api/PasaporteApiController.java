package org.app.spacepassport.controller.api;

import jakarta.validation.Valid;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.VistaPrevia;
import org.app.spacepassport.ruta.Ruta;
import org.app.spacepassport.service.PasaporteService;
import org.app.spacepassport.service.SelloService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viajeros/{viajeroId}")
public class PasaporteApiController {

    private final PasaporteService pasaporteService;
    private final SelloService selloService;

    public PasaporteApiController(PasaporteService pasaporteService, SelloService selloService) {
        this.pasaporteService = pasaporteService;
        this.selloService = selloService;
    }

    @GetMapping("/pasaporte")
    public Pasaporte obtenerPasaporte(@PathVariable Long viajeroId) {
        return pasaporteService.obtener(viajeroId);
    }

    @GetMapping("/ruta")
    public Ruta obtenerRuta(@PathVariable Long viajeroId) {
        return pasaporteService.obtenerRuta(viajeroId);
    }

    @GetMapping("/fichas/{planetaId}")
    public VistaPrevia vistaPrevia(@PathVariable Long viajeroId, @PathVariable Long planetaId) {
        return pasaporteService.vistaPrevia(viajeroId, planetaId);
    }

    // Devuelve el pasaporte actualizado para que la página lo vuelva a pintar
    @PostMapping("/sellos")
    @ResponseStatus(HttpStatus.CREATED)
    public Pasaporte sellar(@PathVariable Long viajeroId, @Valid @RequestBody NuevoSello nuevoSello) {
        selloService.sellar(viajeroId, nuevoSello.planetaId());
        return pasaporteService.obtener(viajeroId);
    }

    @DeleteMapping("/sellos/{selloId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarSello(@PathVariable Long viajeroId, @PathVariable Long selloId) {
        selloService.eliminar(viajeroId, selloId);
    }
}
