package org.app.spacepassport.controller;

import jakarta.validation.Valid;
import org.app.spacepassport.model.Viajero;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/viajeros")
public class ViajeroController {

    private static final String VISTA_LISTA = "viajeros/lista";
    private static final String VISTA_FORMULARIO = "viajeros/formulario";

    private final ViajeroService viajeroService;

    public ViajeroController(ViajeroService viajeroService) {
        this.viajeroService = viajeroService;
    }

    @InitBinder
    public void configurarBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("viajeros", viajeroService.obtenerTodos());
        MigaNavegacion.mostrar(model, MigaNavegacion.VIAJEROS.etiqueta());
        return VISTA_LISTA;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("viajero", new FormularioViajero());
        return mostrarFormulario(model, "Nuevo viajero", "/viajeros", "Nuevo viajero");
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("viajero") FormularioViajero formulario, BindingResult resultado,
                        Model model, RedirectAttributes redireccion) {
        Viajero viajero;

        if (resultado.hasErrors()) {
            return mostrarFormulario(model, "Nuevo viajero", "/viajeros", "Nuevo viajero");
        }
        viajero = viajeroService.crear(
                formulario.getNombre(), formulario.getFechaNacimiento(), formulario.getPeso());
        redireccion.addFlashAttribute("mensaje", "Viajero creado: " + viajero.getNombre());
        return "redirect:/viajeros";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Viajero viajero = viajeroService.obtenerPorId(id);
        FormularioViajero formulario = new FormularioViajero();
        formulario.setNombre(viajero.getNombre());
        formulario.setFechaNacimiento(viajero.getFechaNacimiento());
        formulario.setPeso(viajero.getPeso());
        model.addAttribute("viajero", formulario);
        return mostrarFormulario(model, "Editar viajero", "/viajeros/" + id, "Editar " + viajero.getNombre());
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("viajero") FormularioViajero formulario,
                             BindingResult resultado, Model model, RedirectAttributes redireccion) {
        Viajero viajero;

        if (resultado.hasErrors()) {
            viajero = viajeroService.obtenerPorId(id);
            return mostrarFormulario(model, "Editar viajero", "/viajeros/" + id, "Editar " + viajero.getNombre());
        }
        viajero = viajeroService.actualizar(
                id, formulario.getNombre(), formulario.getFechaNacimiento(), formulario.getPeso());
        redireccion.addFlashAttribute("mensaje", "Viajero actualizado: " + viajero.getNombre());
        return "redirect:/viajeros";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redireccion) {
        viajeroService.eliminar(id);
        redireccion.addFlashAttribute("mensaje", "Viajero eliminado junto con todos sus sellos");
        return "redirect:/viajeros";
    }

    private String mostrarFormulario(Model model, String titulo, String accion, String paginaActual) {
        MigaNavegacion.mostrar(model, paginaActual, MigaNavegacion.VIAJEROS);
        model.addAttribute("titulo", titulo);
        model.addAttribute("accion", accion);
        return VISTA_FORMULARIO;
    }
}
