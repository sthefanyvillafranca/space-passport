package org.app.spacepassport.nasa;

import org.app.spacepassport.exception.BusquedaNoValidaException;

import java.util.Locale;
import java.util.regex.Pattern;

// Construye las consultas ADQL que se mandan al servicio TAP de la NASA
public final class ConsultaNasa {

    // Letras, números, espacios, punto, más, guion y apóstrofo ("Teegarden's Star b").
    // Sin %, _, = ni comillas dobles; el apóstrofo se escapa en cada consulta para que no cierre el texto
    private static final Pattern TEXTO_PERMITIDO = Pattern.compile("[A-Za-z0-9 .+'\\-]{3,40}");

    private static final String COLUMNAS_BUSQUEDA = "pl_name,hostname,disc_year";
    // Datos para las tarjetas del resumen anual; con la procedencia y los límites, para no dar por medida
    // una masa que la NASA estima o solo acota (igual que en la tarjeta del pasaporte)
    private static final String COLUMNAS_POR_ANIO = COLUMNAS_BUSQUEDA
            + ",disc_pubdate,pl_rade,pl_bmasse,pl_orbper,pl_insol,sy_dist,discoverymethod"
            + ",pl_bmassprov,pl_bmasselim,pl_rade_reflink,pl_radelim";
    // pl_bmassprov y pl_rade_reflink dicen si la masa y el radio son medidos o estimados
    private static final String COLUMNAS_COMPLETAS = "pl_name,hostname,pl_rade,pl_bmasse,pl_orbper,pl_insol,st_teff,sy_dist,"
            + "ra,dec,disc_year,discoverymethod,pl_bmassprov,pl_rade_reflink,pl_bmasselim,pl_radelim";

    // Los datos que necesita la tarjeta: radio, masa, periodo, energía recibida y distancia
    private static final String FICHA_COMPLETA = "pl_rade is not null and pl_bmasse is not null"
            + " and pl_orbper is not null and pl_insol is not null and sy_dist is not null";

    private ConsultaNasa() {
    }

    // Sin "top": la NASA aplica el límite antes de ordenar y podría dejar fuera el resultado exacto
    public static String buscarPorNombre(String texto) {
        return "select " + COLUMNAS_BUSQUEDA + " from pscomppars where upper(pl_name) like '%"
                + escaparApostrofos(validar(texto).toUpperCase(Locale.ROOT)) + "%'";
    }

    public static String obtenerPorNombreExacto(String nombre) {
        return "select " + COLUMNAS_COMPLETAS + " from pscomppars where pl_name = '"
                + escaparApostrofos(validar(nombre)) + "'";
    }

    public static String conFichaCompleta() {
        return "select " + COLUMNAS_BUSQUEDA + " from pscomppars where " + FICHA_COMPLETA;
    }

    // st_teff aparte de COLUMNAS_POR_ANIO: la zona habitable de Curiosidades depende de la temperatura de la estrella
    public static String descubiertosEn(int anio) {
        return "select " + COLUMNAS_POR_ANIO + ",st_teff from pscomppars where disc_year = " + anio;
    }

    // Renombra las columnas a anio y total: así el JSON de la NASA ya trae los nombres que devolvemos
    public static String estadisticasDescubrimientos() {
        return "select disc_year as anio, count(pl_name) as total from pscomppars "
                + "where disc_year is not null group by disc_year order by disc_year";
    }

    static String validar(String texto) {
        String limpio = texto == null ? "" : texto.trim();
        if (!TEXTO_PERMITIDO.matcher(limpio).matches()) {
            throw new BusquedaNoValidaException(
                    "Escribe entre 3 y 40 caracteres: letras, números, espacios, punto, más, guion o apóstrofo");
        }
        return limpio;
    }

    // En ADQL, como en SQL, un apóstrofo dentro de un texto entre comillas se escribe doble
    private static String escaparApostrofos(String texto) {
        return texto.replace("'", "''");
    }
}
