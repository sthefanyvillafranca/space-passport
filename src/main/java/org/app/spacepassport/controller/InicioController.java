package org.app.spacepassport.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/pasaporte/nuevo";
    }

    @GetMapping("/estadisticas")
    public String estadisticas(Model model) {
        model.addAttribute("titulo", "Estadísticas NASA");
        MigaNavegacion.mostrar(model, "Estadísticas");
        return "estadisticas";
    }
}
