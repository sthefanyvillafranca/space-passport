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
                "select pl_name,hostname,pl_rade,pl_bmasse,pl_orbper,pl_insol,st_teff,sy_dist,ra,dec,disc_year,discoverymethod,"
                        + "pl_bmassprov,pl_rade_reflink,pl_bmasselim,pl_radelim from pscomppars where pl_name = 'Kepler-22 b'",
                ConsultaNasa.obtenerPorNombreExacto("Kepler-22 b"));
    }

    @Test
    void laConsultaExactaDuplicaElApostrofoDelNombre() {
        assertEquals(
                "select pl_name,hostname,pl_rade,pl_bmasse,pl_orbper,pl_insol,st_teff,sy_dist,ra,dec,disc_year,discoverymethod,"
                        + "pl_bmassprov,pl_rade_reflink,pl_bmasselim,pl_radelim from pscomppars where pl_name = 'Teegarden''s Star b'",
                ConsultaNasa.obtenerPorNombreExacto("Teegarden's Star b"));
    }

    @Test
    void laBusquedaDuplicaElApostrofoDelTexto() {
        assertEquals(
                "select pl_name,hostname,disc_year from pscomppars where upper(pl_name) like '%TEEGARDEN''S%'",
                ConsultaNasa.buscarPorNombre("Teegarden's"));
    }

    // Solo con caracteres permitidos: los apóstrofos duplicados quedan dentro de un único texto entre comillas
    @Test
    void unIntentoDeCerrarElTextoConApostrofosSeQuedaDentroDelTexto() {
        assertEquals(
                "select pl_name,hostname,disc_year from pscomppars where upper(pl_name) like '%KEP'' OR ''A'' LIKE ''A%'",
                ConsultaNasa.buscarPorNombre("Kep' or 'a' like 'a"));
        assertEquals(
                "select pl_name,hostname,pl_rade,pl_bmasse,pl_orbper,pl_insol,st_teff,sy_dist,ra,dec,disc_year,discoverymethod,"
                        + "pl_bmassprov,pl_rade_reflink,pl_bmasselim,pl_radelim from pscomppars where pl_name = 'Kep'' or ''a'' like ''a'",
                ConsultaNasa.obtenerPorNombreExacto("Kep' or 'a' like 'a"));
    }

    @Test
    void elSorteoSoloPideLosPlanetasConTodosLosDatosDeLaTarjeta() {
        assertEquals(
                "select pl_name,hostname,disc_year from pscomppars where pl_rade is not null and pl_bmasse is not null"
                        + " and pl_orbper is not null and pl_insol is not null and sy_dist is not null",
                ConsultaNasa.conFichaCompleta());
    }

    @Test
    void losDescubiertosDeUnAnioIncluyenLosDatosDeLasCuriosidadesYLaDistancia() {
        assertEquals(
                "select pl_name,hostname,disc_year,disc_pubdate,pl_rade,pl_bmasse,pl_orbper,pl_insol,sy_dist,discoverymethod"
                        + ",pl_bmassprov,pl_bmasselim,pl_rade_reflink,pl_radelim,st_teff from pscomppars where disc_year = 1999",
                ConsultaNasa.descubiertosEn(1999));
    }

    @ParameterizedTest
    @ValueSource(strings = {"51 Peg b", "PSR B1257+12 b", "TRAPPIST-1 e", "tau Boo b", "Teegarden's Star b"})
    void aceptaNombresRealesDeLaNasa(String nombre) {
        assertEquals(nombre, ConsultaNasa.validar(nombre));
    }

    // Un =, un %, un _ o unas comillas dobles cambiarían el significado de la consulta
    @ParameterizedTest
    @ValueSource(strings = {"Kepler' or '1'='1", "Kepler%", "Kep_er", "Kepler \"22\"", "ab", "", "   "})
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
