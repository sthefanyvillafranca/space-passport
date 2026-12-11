# springboot-space-passport

Proyecto de Spring Boot para crear una API. Usa la API de la NASA y creamos nuestro propio servicio.

**La idea:** un pasaporte interestelar. Cada viajero sella exoplanetas reales de la NASA, y la aplicación calcula su edad y su peso en cada planeta, la distancia, cuánto tardaría en llegar y su ruta entre estrellas.

## Cómo arrancarlo

1. Abre **XAMPP** y pulsa **Start** en **MySQL**.
2. Arranca la aplicación: **Run** en `SpacePassportApplication` (IntelliJ), o en la carpeta del proyecto:
   ```
   .\mvnw.cmd spring-boot:run
   ```
3. Abre **http://localhost:8080**.

La base de datos `space_passport` se crea sola, y la primera vez se cargan 4 planetas de ejemplo y una viajera de ejemplo.

## Qué se puede hacer

| Página | Para qué |
|---|---|
| `/pasaporte/nuevo` | Emitir un pasaporte (nombre, fecha de nacimiento y peso) |
| `/viajeros/{id}/pasaporte` | El pasaporte, con dos pestañas: **Mi pasaporte** (tarjetas y ruta) y **Elegir destino** (catálogo, buscador de la NASA, destacados, planeta al azar y planetas del año en que naciste) |
| `/viajeros` | Gestionar viajeros: listar, crear, editar, borrar (con todos sus sellos, tras confirmar) y abrir su pasaporte |
| `/planetas`, `/estrellas` | Ver, crear, editar y borrar planetas y estrellas |
| `/estadisticas` | Gráfico de planetas descubiertos por año, con datos agrupados de NASA Exoplanet Archive |

El alta desde `/pasaporte/nuevo` y la gestión de viajeros usan el mismo `ViajeroService`, igual que el pasaporte, los sellos y el MCP.

## Cómo está organizado

Cada petición viaja siempre en el mismo sentido:

```
Navegador ──▶ controller/      (páginas HTML con Thymeleaf)
          ──▶ controller/api/  (JSON, lo usa pasaporte.js)
Claude    ──▶ mcp/             (herramientas para una IA)
                    │
                    ▼
               service/        las reglas: ¿existe el viajero?, no se sella dos veces…
                    │
       ┌────────────┼──────────────┐
       ▼            ▼              ▼
  repository/     nasa/        ficha/ y ruta/
  (MySQL)         (NASA)       (cálculos, sin base de datos)
```

| Paquete | Qué hay |
|---|---|
| `model/` | Las entidades: `Estrella`, `Planeta`, `Viajero`, `Sello` |
| `repository/` | Spring Data: lee y escribe cada tabla |
| `service/` + `service/impl/` | Las reglas, una interfaz y su implementación |
| `controller/`, `controller/api/`, `mcp/` | Las puertas de entrada: no deciden nada, llaman a un servicio |
| `nasa/` | Consultas a NASA Exoplanet Archive, caché y curiosidades |
| `ficha/`, `ruta/` | Los cálculos: edad y peso en el planeta, margen del peso estimado, distancia en 3D entre estrellas |
| `prediccion/` | El algoritmo que aprende de los datos: una recta de mínimos cuadrados (`RegresionLineal`). No sabe nada de planetas |
| `pasaporte/` | Los datos que se devuelven en JSON |
| `config/`, `exception/` | Arranque, datos iniciales y errores con nombre |

## Qué se guarda y qué se calcula

**Se guarda en MySQL:**
- `estrella` y `planeta`: los datos de la NASA, al traer un planeta.
- `viajero`: nombre, fecha de nacimiento y peso.
- `sello`: qué viajero selló qué planeta y cuándo. Es la tabla intermedia de la relación N:M entre viajero y planeta.

**Se calcula cada vez, sin guardarse:** la edad del viajero, su edad y su peso en cada planeta, el margen del peso, la duración del viaje, si el planeta es habitable y la ruta. Así nunca se quedan desactualizados.

**Se aprende al arrancar:** el modelo del margen del peso, con la copia de `src/main/resources/datos/planetas-medidos.csv` (ver abajo).

## El margen del peso

Casi la mitad de las masas de NASA Exoplanet Archive (3.036 de 6.476 planetas el 11 de diciembre de 2026) no están medidas: la NASA las calcula a partir del radio (`pl_bmassprov = "M-R relationship"`). Pero dos planetas del mismo radio pueden tener masas muy distintas, según de qué estén hechos. Por eso, cuando la masa sale de un radio medido, la ficha da el peso más probable y además `pesoMinimo` y `pesoMaximo`: entre cuánto y cuánto suele estar el de verdad.

Cómo se calcula:

1. Al arrancar, `ModeloMasaRadio` lee los 1.800 planetas con masa **y** radio medidos y ajusta, por cada `TipoPlaneta`, una recta `log10(masa) = a + b · log10(radio)` (`RegresionLineal`).
2. De cada recta guarda `sigma`: cuánto se apartan de ella las masas reales. El margen es ×/÷ 10^sigma (hoy, de ×/÷ 2,9 en los gigantes a ×/÷ 4,1 en los rocosos).
3. `CalculadoraFicha` divide y multiplica el peso por ese factor. Por eso el margen no es simétrico en kilos: en Kepler-257 d, 53 kg ÷ 3,65 = 14,5 kg y 53 kg × 3,65 = 194 kg.

La edad no lleva margen: el periodo orbital se mide con mucha precisión. Tampoco lo llevan los planetas cuyo radio estima la NASA a partir de la masa (como 51 Peg b): el modelo ha aprendido la masa a partir del radio, no al revés.

Para regenerar los datos de entrenamiento con el catálogo del día:

```
curl -o pscomppars.csv "https://exoplanetarchive.ipac.caltech.edu/TAP/sync?query=select+pl_name,pl_rade,pl_bmasse,pl_bmassprov,pl_rade_reflink+from+pscomppars&format=csv"
python docs/datos/exportar_planetas_medidos.py pscomppars.csv src/main/resources/datos/planetas-medidos.csv
```

Después hay que actualizar los valores esperados de `ModeloMasaRadioTest` y `CalculadoraFichaTest`: están fijados a la copia actual a propósito.

## API (JSON)

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/viajeros/{id}/pasaporte` | Pasaporte con la ficha de cada sello |
| GET | `/api/viajeros/{id}/ruta` | Ruta en el orden de los sellos |
| GET | `/api/viajeros/{id}/fichas/{planetaId}` | Tarjeta de un planeta sin sellarlo |
| POST | `/api/viajeros/{id}/sellos` | Sellar: `{"planetaId": 2}` |
| DELETE | `/api/viajeros/{id}/sellos/{selloId}` | Quitar un sello |
| POST | `/api/viajeros` | Crear viajero: `{"nombre":"Ada","fechaNacimiento":"2000-01-01","peso":60}`. Responde 201 con la cabecera `Location` |
| GET | `/api/viajeros/{id}` | Un viajero: id, nombre, fecha de nacimiento y peso |
| GET | `/api/nasa/planetas?nombre=Kepler` | Buscar en la NASA |
| POST | `/api/nasa/planetas` | Traer un planeta al catálogo: `{"nombre": "Kepler-22 b"}` |
| GET | `/api/nasa/planetas/aleatorio` | Un planeta al azar |
| GET | `/api/nasa/planetas/descubiertos/{anio}` | Planetas descubiertos ese año |
| GET | `/api/estrellas` | Las estrellas del catálogo |
| GET | `/api/estrellas/{id}/planetas` | Los planetas de una estrella |
| GET | `/api/planetas` | Los planetas del catálogo, con si son habitables |
| GET | `/api/planetas/habitables` | Solo los habitables: en la zona habitable y rocosos |
| GET | `/api/estadisticas/por-anio` | Planetas descubiertos cada año según la NASA, para el gráfico |

## Colección Postman

Importa `docs/postman/Space-Passport.postman_collection.json` en Postman. Usa la variable `baseUrl` (por defecto `http://localhost:8080`) y ejecuta las peticiones en orden; las pruebas guardan automáticamente los identificadores de viajero, planeta y sello para las llamadas siguientes. Las peticiones que llaman a NASA requieren conexión a Internet.

Los errores llegan como JSON con un campo `detail`: 404 (no existe), 409 (ya está sellado), 400 (datos no válidos) y 503 (la NASA no responde).

## Usarlo desde una IA (MCP)

La aplicación también es un **servidor MCP** en `http://localhost:8080/mcp`: una IA como Claude puede buscar planetas, ver un pasaporte o sellar un planeta usando los mismos servicios que la página. Con la aplicación arrancada, al abrir el proyecto con Claude Code el archivo `.mcp.json` lo conecta solo. Prueba con: *"Enséñame el pasaporte de la Viajera de ejemplo en Space-Passport"*.

El proyecto no usa ninguna clave de IA: es la IA la que llama al servidor. Por seguridad, la aplicación solo acepta conexiones desde el propio ordenador.

## Pruebas

```
.\mvnw.cmd test
```

`SpacePassportApplicationTests` necesita MySQL arrancado; el resto no. En GitHub, cada push ejecuta todas las pruebas con una base de datos MariaDB temporal.
