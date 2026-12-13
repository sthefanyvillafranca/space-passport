package org.app.spacepassport.controller;

import jakarta.validation.Valid;
import org.app.spacepassport.model.Viajero;
import org.app.spacepassport.service.PlanetaService;
import org.app.spacepassport.service.ViajeroService;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PasaporteController {

    private static final String VISTA_NUEVO = "pasaporte-nuevo";

    private final ViajeroService viajeroService;
    private final PlanetaService planetaService;

    public PasaporteController(ViajeroService viajeroService, PlanetaService planetaService) {
        this.viajeroService = viajeroService;
        this.planetaService = planetaService;
    }

    // Los textos vacíos se guardan como null
    @InitBinder
    public void configurarBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    // Sirve la página; los sellos los pide y los pinta pasaporte.js a través de la API
    @GetMapping("/viajeros/{viajeroId}/pasaporte")
    public String pasaporte(@PathVariable Long viajeroId, Model model) {
        MigaNavegacion.mostrar(model, "Pasaporte", MigaNavegacion.VIAJEROS);
        model.addAttribute("viajeroId", viajeroId);
        model.addAttribute("planetas", planetaService.obtenerConElSistemaSolarPrimero());
        return "pasaporte";
    }

    @GetMapping("/pasaporte/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("formulario", new FormularioViajero());
        return mostrarNuevo(model);
    }

    @PostMapping("/pasaporte")
    public String emitir(@Valid @ModelAttribute("formulario") FormularioViajero formulario, BindingResult resultado,
                         Model model, RedirectAttributes redireccion) {
        Viajero viajero;

        if (resultado.hasErrors()) {
            return mostrarNuevo(model);
        }
        viajero = viajeroService.crear(
                formulario.getNombre(), formulario.getFechaNacimiento(), formulario.getPeso());
        redireccion.addFlashAttribute("mensaje", "Pasaporte emitido para " + viajero.getNombre());
        return "redirect:/viajeros/" + viajero.getId() + "/pasaporte";
    }

    private String mostrarNuevo(Model model) {
        model.addAttribute("titulares", viajeroService.obtenerTodos());
        return VISTA_NUEVO;
    }
}
