package org.app.spacepassport.controller;

import org.app.spacepassport.glosario.Glosario;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// La página del glosario: las mismas definiciones que da la herramienta "glosario" del MCP
@Controller
public class GlosarioController {

    @GetMapping("/glosario")
    public String glosario(Model model) {
        model.addAttribute("secciones", Glosario.SECCIONES);
        MigaNavegacion.mostrar(model, "Glosario");
        return "glosario";
    }
}
