# Hoja de ruta de Space-Passport

Qué hay hecho, dónde está y qué falta. Todo lo que aparece aquí está en GitHub: cada fase tiene su commit y las grandes, su issue y su pull request. Para arrancar el proyecto, mira el [README](../README.md).

**Estado (6 de diciembre de 2026)**
- `main` tiene todo lo hecho: las fases 0 a 7, integradas con el [PR #2](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/2), y las fases 8 y 9 y el README, integrados con el [PR #9](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/9).
- 160 pruebas automáticas en verde.

## Lo que está hecho

### 0 · Punto de partida
Estructura del proyecto Spring Boot, la propuesta (`docs/propuestas/`), el borrador del SQL (`docs/sql/`) y las primeras clases del modelo.
*Commits `0cb7e7f` a `618416b`.*

### 1 · Modelo y base de datos · [issue #1](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/1)
- `Estrella`, `Planeta`, `Viajero` y `Sello` con sus tipos (medidas en `Double`, fechas en `LocalDate`), relaciones, claves foráneas y nombres únicos.
- Hibernate crea las tablas solo (`ddl-auto=update`), con el dialecto MySQL que necesita la MariaDB de XAMPP.
- **Dónde:** `model/`, `application.properties`.
- **Cómo verlo:** al arrancar la app aparece la base de datos `space_passport` con sus 4 tablas.

*Commits `12e378e`, `099946e`.*

### Pruebas automáticas
GitHub Actions ejecuta todas las pruebas en cada push y en cada pull request, con una base de datos MariaDB temporal (`.github/workflows/ci.yml`).
*Commit `eba3c77`.*

### 2 · Estrellas y planetas · [issue #3](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/3)
- Listar, crear, editar y borrar con Thymeleaf. Hay validaciones, no se repiten nombres y no se puede borrar una estrella con planetas.
- Al arrancar por primera vez se cargan 4 planetas reales de ejemplo.
- **Dónde:** `controller/EstrellaController`, `controller/PlanetaController`, `service/`, `templates/estrellas/`, `templates/planetas/`, `config/DatosIniciales`.
- **Cómo verlo:** `/estrellas` y `/planetas`.

*Commit `9bad02f`.*

### 3 · Cálculos de la ficha · [issue #4](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/4)
- Edad en el planeta, gravedad y peso allí, distancia en años luz, duración del viaje a la velocidad de la Voyager 1, si es habitable y el tipo de planeta.
- **Dónde:** `ficha/CalculadoraFicha`, `ficha/DatosViajero`, `ficha/TipoPlaneta`.

*Commit `62c94ad`.*

### 4 · Sello y pasaporte · [issue #5](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/5)
- Sellar y quitar sellos; un planeta no se puede sellar dos veces en el mismo pasaporte.
- El pasaporte calcula la ficha de cada sello y la muestra como tarjeta de embarque.
- La API JSON devuelve los errores 404, 409 y 400 con un mensaje.
- Alta provisional de pasaportes en `/pasaporte/nuevo`.
- **Dónde:** `service/SelloService`, `service/PasaporteService`, `controller/api/PasaporteApiController`, `templates/pasaporte.html`, `static/js/pasaporte.js`.
- **Cómo verlo:** `/viajeros/1/pasaporte` y `GET /api/viajeros/1/pasaporte`.

*Commit `8140d8b`.*

### 5 · Vista previa e impresión · [issue #6](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/6)
- La tarjeta de un planeta se ve antes de sellarlo.
- Se puede imprimir una tarjeta o el pasaporte entero en A4.
- **Cómo verlo:** `GET /api/viajeros/1/fichas/{planetaId}` y el botón "Imprimir pasaporte".

*Commit `b81818f`.*

### 6 · Búsqueda en la NASA · [issue #7](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/7)
- Busca planetas por nombre en NASA Exoplanet Archive y los trae al catálogo con su estrella, sin duplicar.
- Las consultas son seguras frente a textos maliciosos, y si la NASA no responde se devuelve un 503 con mensaje.
- **Dónde:** `nasa/ClienteNasa`, `nasa/ConsultaNasa`, `service/ImportacionNasaService`, `controller/api/NasaApiController`.
- **Cómo verlo:** `GET /api/nasa/planetas?nombre=Kepler`.

*Commit `b81818f`.*

### 7 · Viaje con escalas · [issue #8](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/issues/8)
- Los sellos, en el orden en que se sellaron, forman la ruta Tierra → planeta → planeta…
- Cada tramo usa la distancia real en 3D entre estrellas, calculada con su posición en el cielo, y se compara con el viaje directo.
- **Dónde:** `ficha/Posicion`, `ruta/CalculadoraRuta`.
- **Cómo verlo:** `GET /api/viajeros/1/ruta` y "Tu viaje" en el pasaporte.

*Commit `f13ba88`.*

### 8 · Ayuda para elegir planeta y datos honestos · [PR #9](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/9)
- **Pestañas en el pasaporte:** "Mi pasaporte" y "Elegir destino".
- **Formas de elegir planeta:** 6 destacados, "Sorpréndeme" (uno al azar) y los planetas descubiertos el año en que naciste, cada uno con una curiosidad calculada por el servidor.
- **Datos honestos:** "¿Habitable?" solo si el planeta está en la zona habitable **y** es rocoso. La tarjeta marca con ≈ la masa o el radio que la NASA estimó en vez de medir.
- **Comportamiento:**
  - Las listas de la NASA que no cambian se guardan en memoria (caché).
  - Las tarjetas salen en orden de viaje.
  - Los avisos flotan en la parte de abajo de la pantalla.
  - Funciona en el móvil y se puede manejar con el teclado.
- **Dónde:** `nasa/CatalogoNasa`, `nasa/Curiosidades`, `service/BusquedaNasaService`.

*Commit `e082c0e`.*

### 9 · Servidor MCP · [PR #9](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/9)
- Una IA como Claude puede usar la app como herramienta: buscar planetas, sorprender, planetas de un año, listar viajeros, ver un pasaporte, ver una tarjeta y sellar.
- Cada herramienta llama a los servicios que ya existían, así que se aplican las mismas reglas.
- El servidor está en `http://localhost:8080/mcp`, solo acepta conexiones del propio ordenador y no usa ninguna clave de IA.
- **Dónde:** `mcp/HerramientasMcp`, `.mcp.json`.

*Commit `450010e`.*

### README
Cómo arrancar el proyecto, cómo está organizado, qué se guarda y qué se calcula, y la API.
*Commit `bdac0ae`.*

## Lo que falta

**Reparto acordado:** Sthef, el pasaporte y la importación de la NASA (hecho); Virginia, el Viajero, el gráfico y la API de los listados con su colección de Postman; el README (hecho) y la presentación, entre las dos.

Las fechas son una propuesta, contando con entregar hacia el 21 de diciembre. Los puntos 1 a 3 forman parte de la versión mínima de la propuesta.

1. **Gestión de viajeros** · Virginia · hacia el 12 de diciembre
   - Servicio, controlador y páginas: lista, alta, edición y baja, con un enlace "Ver pasaporte" en la lista.
   - `POST /api/viajeros` para dar de alta un viajero en JSON, como dice la propuesta.
   - Decidir qué pasa al borrar un viajero que tiene sellos.
   - Cuando exista `ViajeroService`, el alta provisional (`PasaporteServiceImpl.emitir` y `obtenerTitulares`) y los `buscarViajero` de `SelloServiceImpl` y `PasaporteServiceImpl` deberían usarlo.
2. **API de los listados** · Virginia · hacia el 14 de diciembre
   - `GET /api/estrellas`, `GET /api/estrellas/{id}/planetas`, `GET /api/planetas` y `GET /api/planetas/habitables`, en JSON. Ahora solo existen las páginas `/estrellas` y `/planetas`.
   - Para los habitables, usar el criterio que ya existe (`Espacio.enZonaHabitable`) en vez de escribir otro.
3. **Gráfico de descubrimientos por año** · Virginia · hacia el 16 de diciembre
   - `GET /api/estadisticas/por-anio` y el gráfico con Chart.js.
4. **Postman** · Virginia · hacia el 17 de diciembre
   - Probar la API y guardar la colección en el repositorio.
5. **Confirmar con el profesor** si el MCP entra en la entrega · Sthef · hacia el 11 de diciembre
   - Cuanto antes: de la respuesta depende si se enseña en la demo.
6. **Presentación y demo** · las dos · presentación hacia el 18 de diciembre
   - La demo de la propuesta: importar un planeta, sellarlo y ver el gráfico.

## Fechas

- **Entrega:** hacia el 21 de diciembre (sin fecha oficial todavía).
- **Código congelado** el 18 (solo arreglos).
- **Ensayo de la demo** el 19 y el 20.
- Cada parte llega a `main` con un pull request que revisa la otra, así que conviene abrirlo uno o dos días antes de su fecha.
