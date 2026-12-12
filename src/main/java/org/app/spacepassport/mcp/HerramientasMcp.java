package org.app.spacepassport.mcp;

import org.app.spacepassport.glosario.Glosario;
import org.app.spacepassport.glosario.SeccionGlosario;
import org.app.spacepassport.nasa.Descubrimientos;
import org.app.spacepassport.nasa.ResultadoNasa;
import org.app.spacepassport.pasaporte.Pasaporte;
import org.app.spacepassport.pasaporte.VistaPrevia;
import org.app.spacepassport.ruta.Ruta;
import org.app.spacepassport.service.BusquedaNasaService;
import org.app.spacepassport.service.ImportacionNasaService;
import org.app.spacepassport.service.PasaporteService;
import org.app.spacepassport.service.SelloService;
import org.app.spacepassport.service.ViajeroService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Otra puerta de entrada, como los controladores: cada herramienta llama a los mismos servicios que usa la página.
// Las descripciones las lee Claude para decidir qué herramienta usar y con qué datos
@Component
public class HerramientasMcp {

    // El Wrapped de la página enseña todos los planetas de un año, pero en 2016 son más de 1.500: a una IA le
    // llegaría una respuesta enorme, que puede no caberle. Le basta con el total y los más cercanos
    static final int MAXIMO_DESCUBIERTOS_PARA_LA_IA = 20;

    private final BusquedaNasaService busquedaNasaService;
    private final ImportacionNasaService importacionNasaService;
    private final PasaporteService pasaporteService;
    private final SelloService selloService;
    private final ViajeroService viajeroService;

    public HerramientasMcp(BusquedaNasaService busquedaNasaService, ImportacionNasaService importacionNasaService,
                           PasaporteService pasaporteService, SelloService selloService,
                           ViajeroService viajeroService) {
        this.busquedaNasaService = busquedaNasaService;
        this.importacionNasaService = importacionNasaService;
        this.pasaporteService = pasaporteService;
        this.selloService = selloService;
        this.viajeroService = viajeroService;
    }

    @McpTool(name = "buscar_exoplanetas",
            description = "Busca exoplanetas reales en NASA Exoplanet Archive por parte de su nombre (mínimo 3 letras, "
                    + "por ejemplo 'Kepler-22' o 'TRAPPIST'). Devuelve hasta 15, con el nombre exacto primero.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<ResultadoNasa> buscarExoplanetas(
            @McpToolParam(description = "Texto que contiene el nombre del planeta") String texto) {
        return busquedaNasaService.buscar(texto);
    }

    @McpTool(name = "sorprender",
            description = "Elige al azar un exoplaneta de la NASA que tiene todos los datos para su tarjeta de embarque.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public ResultadoNasa sorprender() {
        return busquedaNasaService.aleatorio();
    }

    @McpTool(name = "planetas_del_anio",
            description = "Exoplanetas descubiertos en un año (por ejemplo, el año en que nació el viajero): el total "
                    + "del año y los " + MAXIMO_DESCUBIERTOS_PARA_LA_IA + " más cercanos, cada uno con una curiosidad. "
                    + "Antes de 1992 no hay ninguno.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public Descubrimientos planetasDelAnio(@McpToolParam(description = "Año, por ejemplo 2006") int anio) {
        Descubrimientos todos = busquedaNasaService.descubiertosEn(anio);
        return new Descubrimientos(todos.anio(), todos.total(),
                todos.planetas().stream().limit(MAXIMO_DESCUBIERTOS_PARA_LA_IA).toList());
    }

    // Las mismas definiciones que la página /glosario: así la IA explica cada término con las mismas palabras
    @McpTool(name = "glosario",
            description = "Qué significa cada dato de la tarjeta (zona habitable, demasiada energía, masa mínima, "
                    + "tipo de planeta, año luz…), cada uno con su fuente. Úsalo para explicar un término con las mismas "
                    + "palabras que la página /glosario, en vez de con las tuyas.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<SeccionGlosario> glosario() {
        return Glosario.SECCIONES;
    }

    @McpTool(name = "listar_viajeros",
            description = "Lista los viajeros que tienen pasaporte, con su id. Úsala para saber qué viajeroId usar.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<Titular> listarViajeros() {
        return viajeroService.obtenerTodos().stream()
                .map(Titular::desde)
                .toList();
    }

    @McpTool(name = "ver_pasaporte",
            description = "Pasaporte de un viajero: sus sellos en orden de viaje y, para cada planeta, su edad y su peso "
                    + "allí, la distancia, la duración del viaje y si podría ser habitable (en la zona habitable y de "
                    + "tamaño rocoso, sin saber si tiene agua o aire); motivoHabitable dice por qué (DEMASIADA_ENERGIA, "
                    + "DEMASIADO_POCA_ENERGIA, DEMASIADO_GRANDE…) y zonaHabitable, entre qué energías está la zona "
                    + "habitable de su estrella. Si pesoEstimado es true, masaMinima, masaMaxima y "
                    + "radioMinimo dicen si la NASA solo da un límite, y pesoMinimo y pesoMaximo entre cuánto suele estar.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public Pasaporte verPasaporte(@McpToolParam(description = "Id del viajero (ver listar_viajeros)") Long viajeroId) {
        return pasaporteService.obtener(viajeroId);
    }

    // Igual que en la página: ver un planeta de la NASA lo añade al catálogo, pero no lo sella
    @McpTool(name = "ver_tarjeta",
            description = "Tarjeta de embarque de un planeta para un viajero, sin sellarla: su edad y su peso allí, "
                    + "la distancia y si podría ser habitable. Si el planeta aún no está en el catálogo, lo trae de la NASA. "
                    + "Los ocho planetas del sistema solar ya están, con su nombre en español ('Marte', 'Júpiter').",
            annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true))
    public VistaPrevia verTarjeta(
            @McpToolParam(description = "Id del viajero (ver listar_viajeros)") Long viajeroId,
            @McpToolParam(description = "Nombre exacto del planeta en la NASA, por ejemplo 'TRAPPIST-1 e'")
            String nombrePlaneta) {
        return pasaporteService.vistaPrevia(viajeroId, idDelPlaneta(nombrePlaneta));
    }

    @McpTool(name = "sellar_planeta",
            description = "Sella un planeta en el pasaporte de un viajero y devuelve el pasaporte actualizado. "
                    + "Un planeta solo se puede sellar una vez por pasaporte.",
            annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, openWorldHint = false))
    public Pasaporte sellarPlaneta(
            @McpToolParam(description = "Id del viajero (ver listar_viajeros)") Long viajeroId,
            @McpToolParam(description = "Nombre exacto del planeta en la NASA, por ejemplo 'TRAPPIST-1 e'")
            String nombrePlaneta) {
        selloService.sellar(viajeroId, idDelPlaneta(nombrePlaneta));
        return pasaporteService.obtener(viajeroId);
    }

    // Lo mismo que el botón "Quitar sello" de la página. Borra, así que va marcada como destructiva: la IA debe avisar
    @McpTool(name = "quitar_sello",
            description = "Quita un sello del pasaporte de un viajero y devuelve el pasaporte actualizado. Borra: "
                    + "confírmalo antes con el usuario. El selloId es el id de cada sello en ver_pasaporte (sellos[].id), "
                    + "no el id del planeta.",
            annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = false,
                    openWorldHint = false))
    public Pasaporte quitarSello(
            @McpToolParam(description = "Id del viajero (ver listar_viajeros)") Long viajeroId,
            @McpToolParam(description = "Id del sello que se quita (ver ver_pasaporte, sellos[].id)") Long selloId) {
        selloService.eliminar(viajeroId, selloId);
        return pasaporteService.obtener(viajeroId);
    }

    // La misma ruta que "Tu viaje con escalas" de la página
    @McpTool(name = "ver_ruta",
            description = "Viaje con escalas de un viajero: de la Tierra a cada planeta sellado, en el orden en que se "
                    + "sellaron, con la distancia en años luz y la duración a la velocidad de la Voyager 1 de cada tramo, "
                    + "el total y la comparación con ir directo. Los tramos dentro del mismo sistema estelar (también "
                    + "dentro del sistema solar) no son un viaje entre estrellas.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public Ruta verRuta(@McpToolParam(description = "Id del viajero (ver listar_viajeros)") Long viajeroId) {
        return pasaporteService.obtenerRuta(viajeroId);
    }

    // Devuelve el planeta del catálogo, o lo trae de la NASA si todavía no está
    private Long idDelPlaneta(String nombrePlaneta) {
        return importacionNasaService.importar(nombrePlaneta).getId();
    }
}
