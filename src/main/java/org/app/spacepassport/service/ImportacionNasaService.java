package org.app.spacepassport.service;

import org.app.spacepassport.model.Planeta;
import org.app.spacepassport.nasa.ResultadoNasa;

import java.util.List;

public interface ImportacionNasaService {

    List<ResultadoNasa> buscar(String texto);

    Planeta importar(String nombre);
}
