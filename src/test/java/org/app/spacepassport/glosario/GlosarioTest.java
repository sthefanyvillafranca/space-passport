package org.app.spacepassport.glosario;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlosarioTest {

    private final List<EntradaGlosario> entradas = Glosario.SECCIONES.stream()
            .flatMap(seccion -> seccion.entradas().stream())
            .toList();

    // El id es el ancla de la página (/glosario#zona-habitable): si se repite, el enlace llevaría a otro término
    @Test
    void cadaTerminoTieneSuPropiaAncla() {
        Set<String> ids = new HashSet<>();
        entradas.forEach(entrada -> assertTrue(ids.add(entrada.id()), "id repetido: " + entrada.id()));
    }

    @Test
    void lasAnclasSonValidasEnUnaUrl() {
        entradas.forEach(entrada -> assertTrue(entrada.id().matches("[a-z0-9-]+"), entrada.id()));
    }

    // Nada sin fuente: es la regla del proyecto
    @Test
    void cadaDefinicionTieneTextoYFuente() {
        entradas.forEach(entrada -> {
            assertFalse(entrada.termino().isBlank(), entrada.id());
            assertFalse(entrada.definicion().isBlank(), entrada.id());
            assertFalse(entrada.fuente().isBlank(), entrada.id());
        });
    }

    // Lo que dice el motivo de "¿Habitable?" en la tarjeta tiene que estar explicado
    @Test
    void explicaLosMotivosDeHabitable() {
        Set<String> ids = new HashSet<>(entradas.stream().map(EntradaGlosario::id).toList());

        assertTrue(ids.containsAll(Set.of("zona-habitable", "demasiada-energia", "demasiado-poca-energia",
                "podria-serlo", "sin-datos", "rocoso")));
    }
}
