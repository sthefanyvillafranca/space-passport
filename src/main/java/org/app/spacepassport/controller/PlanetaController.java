package org.app.spacepassport.controller;

import jakarta.validation.Valid;
import org.app.spacepassport.exception.NombreDuplicadoException;
import org.app.spacepassport.exception.OperacionNoPermitidaException;
import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.service.EstrellaService;
import org.app.spacepassport.service.PlanetaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/planetas")
public class PlanetaController {

    private static final String RUTA = "/planetas";
    private static final MigaNavegacion SECCION = new MigaNavegacion("Planetas", RUTA);
    private static final String TITULO_NUEVO = "Nuevo planeta";
    private static final String TITULO_EDITAR = "Editar planeta";
    private static final String VISTA_LISTA = "planetas/lista";
    private static final String VISTA_FORMULARIO = "planetas/formulario";
    private static final String REDIRECCION_LISTA = "redirect:" + RUTA;

    private final PlanetaService planetaService;
    private final EstrellaService estrellaService;

    public PlanetaController(PlanetaService planetaService, EstrellaService estrellaService) {
        this.planetaService = planetaService;
        this.estrellaService = estrellaService;
    }

    // El id llega por la URL y la estrella por el parámetro estrellaId, nunca desde los campos del planeta;
    // los textos vacíos se guardan como null
    @InitBinder
    public void configurarBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id", "estrella*");
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("planetas", planetaService.obtenerTodos());
        MigaNavegacion.mostrar(model, SECCION.etiqueta());
        return VISTA_LISTA;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("planeta", new Planeta());
        return mostrarFormulario(model, TITULO_NUEVO, RUTA, null, TITULO_NUEVO);
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("planeta") Planeta planeta, BindingResult resultado,
                        @RequestParam(required = false) Long estrellaId,
                        Model model, RedirectAttributes redireccion) {
        comprobarEstrellaElegida(estrellaId, resultado);
        if (resultado.hasErrors()) {
            return mostrarFormulario(model, TITULO_NUEVO, RUTA, estrellaId, TITULO_NUEVO);
        }
        try {
            planetaService.crear(planeta, estrellaId);
        } catch (NombreDuplicadoException e) {
            resultado.rejectValue("nombre", "duplicado", e.getMessage());
            return mostrarFormulario(model, TITULO_NUEVO, RUTA, estrellaId, TITULO_NUEVO);
        }
        redireccion.addFlashAttribute("mensaje", "Planeta creado: " + planeta.getNombre());
        return REDIRECCION_LISTA;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Planeta planeta = planetaService.obtenerPorId(id);
        model.addAttribute("planeta", planeta);
        return mostrarFormulario(model, TITULO_EDITAR, RUTA + "/" + id, planeta.getEstrella().getId(),
                "Editar " + planeta.getNombre());
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("planeta") Planeta planeta,
                             BindingResult resultado, @RequestParam(required = false) Long estrellaId,
                             Model model, RedirectAttributes redireccion) {
        Planeta guardado;

        comprobarEstrellaElegida(estrellaId, resultado);
        if (!resultado.hasErrors()) {
            try {
                planetaService.actualizar(id, planeta, estrellaId);
                redireccion.addFlashAttribute("mensaje", "Planeta actualizado: " + planeta.getNombre());
                return REDIRECCION_LISTA;
            } catch (NombreDuplicadoException e) {
                resultado.rejectValue("nombre", "duplicado", e.getMessage());
            }
        }
        guardado = planetaService.obtenerPorId(id);
        return mostrarFormulario(model, TITULO_EDITAR, RUTA + "/" + id, estrellaId, "Editar " + guardado.getNombre());
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redireccion) {
        try {
            planetaService.eliminar(id);
            redireccion.addFlashAttribute("mensaje", "Planeta eliminado");
        } catch (OperacionNoPermitidaException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECCION_LISTA;
    }

    private void comprobarEstrellaElegida(Long estrellaId, BindingResult resultado) {
        if (estrellaId == null) {
            resultado.rejectValue("estrella", "obligatoria", "Elige una estrella");
        }
    }

    private String mostrarFormulario(Model model, String titulo, String accion, Long estrellaId, String paginaActual) {
        MigaNavegacion.mostrar(model, paginaActual, SECCION);
        model.addAttribute("titulo", titulo);
        model.addAttribute("accion", accion);
        model.addAttribute("estrellaId", estrellaId);
        model.addAttribute("estrellas", estrellaService.obtenerTodas());
        return VISTA_FORMULARIO;
    }
}
