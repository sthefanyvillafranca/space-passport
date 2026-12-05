package org.app.spacepassport.nasa;

import org.app.spacepassport.exception.BusquedaNoValidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsultaNasaTest {

    @Test
    void laBusquedaPasaElTextoAMayusculasYBuscaQueLoContenga() {
        assertEquals(
                "select pl_name,hostname,disc_year from pscomppars where upper(pl_name) like '%KEPLER-22%'",
                ConsultaNasa.buscarPorNombre("  Kepler-22 "));
    }

    @Test
    void laConsultaExactaPideTodasLasColumnasDelPlaneta() {
        assertEquals(
                "select pl_name,hostname,pl_rade,pl_bmasse,pl_orbper,pl_insol,st_teff,sy_dist,ra,dec,disc_year,discoverymethod"
                        + " from pscomppars where pl_name = 'Kepler-22 b'",
                ConsultaNasa.obtenerPorNombreExacto("Kepler-22 b"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"51 Peg b", "PSR B1257+12 b", "TRAPPIST-1 e", "tau Boo b"})
    void aceptaNombresRealesDeLaNasa(String nombre) {
        assertEquals(nombre, ConsultaNasa.validar(nombre));
    }

    // Una comilla, un % o un _ cambiarían el significado de la consulta
    @ParameterizedTest
    @ValueSource(strings = {"Kepler' or '1'='1", "Kepler%", "Kep_er", "ab", "", "   "})
    void rechazaTextosQuePodrianRomperLaConsultaODemasiadoCortos(String texto) {
        assertThrows(BusquedaNoValidaException.class, () -> ConsultaNasa.buscarPorNombre(texto));
    }

    @Test
    void rechazaTextosDeMasDeCuarentaCaracteres() {
        assertThrows(BusquedaNoValidaException.class, () -> ConsultaNasa.validar("K".repeat(41)));
    }

    @Test
    void rechazaNull() {
        assertThrows(BusquedaNoValidaException.class, () -> ConsultaNasa.validar(null));
    }
}
