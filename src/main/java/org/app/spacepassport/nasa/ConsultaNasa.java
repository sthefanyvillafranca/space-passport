package org.app.spacepassport.nasa;

import org.app.spacepassport.exception.BusquedaNoValidaException;

import java.util.Locale;
import java.util.regex.Pattern;

// Construye las consultas ADQL que se mandan al servicio TAP de la NASA
public final class ConsultaNasa {

    // Solo letras, números, espacios, punto, más y guion: así el texto no puede romper la consulta (comillas, %, _)
    private static final Pattern TEXTO_PERMITIDO = Pattern.compile("[A-Za-z0-9 .+\\-]{3,40}");

    private static final String COLUMNAS_BUSQUEDA = "pl_name,hostname,disc_year";
    private static final String COLUMNAS_COMPLETAS =
            "pl_name,hostname,pl_rade,pl_bmasse,pl_orbper,pl_insol,st_teff,sy_dist,ra,dec,disc_year,discoverymethod";

    private ConsultaNasa() {
    }

    // Sin "top": la NASA aplica el límite antes de ordenar y podría dejar fuera el resultado exacto
    public static String buscarPorNombre(String texto) {
        return "select " + COLUMNAS_BUSQUEDA + " from pscomppars where upper(pl_name) like '%"
                + validar(texto).toUpperCase(Locale.ROOT) + "%'";
    }

    public static String obtenerPorNombreExacto(String nombre) {
        return "select " + COLUMNAS_COMPLETAS + " from pscomppars where pl_name = '" + validar(nombre) + "'";
    }

    static String validar(String texto) {
        String limpio = texto == null ? "" : texto.trim();
        if (!TEXTO_PERMITIDO.matcher(limpio).matches()) {
            throw new BusquedaNoValidaException(
                    "Escribe entre 3 y 40 caracteres: letras, números, espacios, punto, más o guion");
        }
        return limpio;
    }
}
