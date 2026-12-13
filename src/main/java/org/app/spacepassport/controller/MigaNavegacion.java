package org.app.spacepassport.controller;

import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;

public record MigaNavegacion(String etiqueta, String ruta) {

    static final MigaNavegacion VIAJEROS = new MigaNavegacion("Viajeros", "/viajeros");

    static void mostrar(Model model, String paginaActual, MigaNavegacion... anteriores) {
        List<MigaNavegacion> migas = new ArrayList<>(List.of(anteriores));
        migas.add(new MigaNavegacion(paginaActual, null));
        model.addAttribute("migas", migas);
    }
}
