package org.app.spacepassport.controller;

import jakarta.validation.Valid;
import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.model.Estrella;
import org.app.spacepassport.service.EstrellaService;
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
@RequestMapping("/estrellas")
public class EstrellaController {

    private static final String RUTA = "/estrellas";
    private static final MigaNavegacion SECCION = new MigaNavegacion("Estrellas", RUTA);
    private static final String TITULO_NUEVA = "Nueva estrella";
    private static final String TITULO_EDITAR = "Editar estrella";
    private static final String VISTA_LISTA = "estrellas/lista";
    private static final String VISTA_FORMULARIO = "estrellas/formulario";
    private static final String REDIRECCION_LISTA = "redirect:" + RUTA;

    private final EstrellaService estrellaService;

    public EstrellaController(EstrellaService estrellaService) {
        this.estrellaService = estrellaService;
    }

    // El id solo llega por la URL, nunca desde el formulario; los textos vacíos se guardan como null
    @InitBinder
    public void configurarBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id");
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("estrellas", estrellaService.obtenerTodas());
        MigaNavegacion.mostrar(model, SECCION.etiqueta());
        return VISTA_LISTA;
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("estrella", new Estrella());
        return mostrarFormulario(model, TITULO_NUEVA, RUTA, TITULO_NUEVA);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("estrella") Estrella estrella, BindingResult resultado,
                        Model model, RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            return mostrarFormulario(model, TITULO_NUEVA, RUTA, TITULO_NUEVA);
        }
        try {
            estrellaService.crear(estrella);
        } catch (NombreDuplicadoException e) {
            resultado.rejectValue("nombre", "duplicado", e.getMessage());
            return mostrarFormulario(model, TITULO_NUEVA, RUTA, TITULO_NUEVA);
        }
        redireccion.addFlashAttribute("mensaje", "Estrella creada: " + estrella.getNombre());
        return REDIRECCION_LISTA;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Estrella estrella = estrellaService.obtenerPorId(id);
        model.addAttribute("estrella", estrella);
        return mostrarFormulario(model, TITULO_EDITAR, RUTA + "/" + id, "Editar " + estrella.getNombre());
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("estrella") Estrella estrella,
                             BindingResult resultado, Model model, RedirectAttributes redireccion) {
        Estrella guardada;

        if (!resultado.hasErrors()) {
            try {
                estrellaService.actualizar(id, estrella);
                redireccion.addFlashAttribute("mensaje", "Estrella actualizada: " + estrella.getNombre());
                return REDIRECCION_LISTA;
            } catch (NombreDuplicadoException e) {
                resultado.rejectValue("nombre", "duplicado", e.getMessage());
            }
        }
        guardada = estrellaService.obtenerPorId(id);
        return mostrarFormulario(model, TITULO_EDITAR, RUTA + "/" + id, "Editar " + guardada.getNombre());
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redireccion) {
        try {
            estrellaService.eliminar(id);
            redireccion.addFlashAttribute("mensaje", "Estrella eliminada");
        } catch (OperacionNoPermitidaException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECCION_LISTA;
    }

    private String mostrarFormulario(Model model, String titulo, String accion, String paginaActual) {
        MigaNavegacion.mostrar(model, paginaActual, SECCION);
        model.addAttribute("titulo", titulo);
        model.addAttribute("accion", accion);
        return VISTA_FORMULARIO;
    }
}
