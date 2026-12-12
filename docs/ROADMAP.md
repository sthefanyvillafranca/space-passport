# Hoja de ruta de Space-Passport

Qué hay hecho, dónde está y qué falta. Todo lo que aparece aquí está en GitHub: cada fase tiene su commit y las grandes, su issue y su pull request. Para arrancar el proyecto, mira el [README](../README.md).

**Estado (9 de diciembre de 2026)**
- **La versión mínima de la propuesta está completa.** Lo que queda es preparar la entrega.
- `main` tiene todo lo hecho:
  - las fases 0 a 7, con el [PR #2](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/2);
  - las fases 8 y 9 y el README, con el [PR #9](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/9);
  - la gestión de viajeros, con el [PR #11](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/11);
  - la propuesta versión 2, con el [PR #12](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/12);
  - la API de los listados, el gráfico y Postman, con el [PR #13](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/13).
- 186 pruebas automáticas en verde.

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

### 10 · Gestión de viajeros · [PR #11](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/11)
- Lista, alta, edición y baja de viajeros, con un enlace "Ver pasaporte" en la lista.
- `POST /api/viajeros` da de alta un viajero en JSON, como dice la propuesta, y `GET /api/viajeros/{id}` lo devuelve.
- Al confirmar el borrado, se eliminan primero todos sus sellos y después el viajero, dentro de una transacción.
- El alta desde `/pasaporte/nuevo`, el pasaporte, los sellos y el MCP usan el mismo `ViajeroService`.
- **Dónde:** `service/ViajeroService`, `controller/ViajeroController`, `controller/api/ViajeroApiController`, `templates/viajeros/`.
- **Cómo verlo:** `/viajeros` y `GET /api/viajeros/1`.

*Integrada el 8 de diciembre.*

### 11 · Propuesta, versión 2 · [PR #12](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/12)
- La propuesta (`docs/propuestas/`) cuenta lo que el proyecto hace hoy:
  - datos de la NASA del 8 de diciembre;
  - la API real con su estado;
  - el reparto con fechas;
  - las fuentes citadas: la NASA para la velocidad de la Voyager 1, y Kasting y otros (1993) para la zona habitable.
- La versión 1 sigue en el historial del archivo.

*Commit `7a18cb7`.*

### 12 · API de los listados, gráfico y Postman · [PR #13](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/13)
- **Listados en JSON:** `GET /api/estrellas`, `GET /api/estrellas/{id}/planetas`, `GET /api/planetas` y `GET /api/planetas/habitables`.
- **Habitable:** cada planeta lo calcula con la misma regla que la ficha (`Espacio.habitable`): en la zona habitable **y** rocoso. Si falta el dato, es `null`.
- **Gráfico:** `GET /api/estadisticas/por-anio` devuelve cuántos planetas se descubrieron cada año, contados por la propia NASA. La página `/estadisticas` lo dibuja con Chart.js.
- **Postman:** la colección prueba toda la API y guarda los ids para las peticiones siguientes.
- **Dónde:** `controller/api/EstrellaApiController`, `PlanetaApiController`, `EstadisticasApiController`, `templates/estadisticas.html`, `docs/postman/`.
- **Cómo verlo:** "Estadísticas" en el menú, y `GET /api/planetas/habitables`.

*Commits `c5835d2` y `1c24bbe`.*

## Lo que falta

**Reparto acordado inicialmente:**
- Sthef: el pasaporte y la importación de la NASA. Hecho.
- Virginia: el Viajero, la API de los listados, el gráfico y Postman. Hecho.
- Entre las dos: el README (hecho) y la presentación.

Las fechas son una propuesta, contando con entregar hacia el 21 de diciembre.

1. **Confirmar con el profesor** si el MCP entra en la entrega · Sthef · hacia el 11 de diciembre
   - Cuanto antes: de la respuesta depende si se enseña en la demo.
2. **Presentación y demo** · las dos · presentación hacia el 18 de diciembre
   - La demo de la propuesta: importar un planeta, sellarlo y ver el gráfico.
3. **Si se vuelve a entregar la propuesta** · Sthef
   - Marcar como hechos los listados, el gráfico y Postman, que en la versión 2 aún salen "en curso".
   - Si entra la rama `sthef-peso-con-margen`: la zona habitable ya no es la de Kasting y otros (1993) con 0,35–1,1, sino la de Kopparapu et al. (2014), que la actualiza y depende de la temperatura de la estrella. Citarla también en la presentación.

**Si sobra tiempo** (ampliaciones de la propuesta, ninguna obligatoria):
- Más gráficos: planetas por método de descubrimiento y por tipo.
- Planeta gemelo y comparador de dos planetas.
- Retoques: el gráfico con los colores de la app, y que Postman borre al final el viajero de prueba que crea.
- **Datos que no son una medida y margen del peso** · en curso en la rama `sthef-peso-con-margen` (ver el README):
  - la tarjeta distingue la masa estimada, la mínima (`Msini`) y los límites de la NASA (`pl_bmasselim`, `pl_radelim`), con ≈, ≥ o ≤;
  - cuando la NASA saca la masa del radio, la API da `pesoMinimo` y `pesoMaximo`, aprendidos de 1.305 planetas medidos con precisión y sin límites;
  - "¿Habitable?" dice "Podría serlo" y usa la zona habitable de Kopparapu et al. (2014), que depende de la temperatura de la estrella.
- **Sistema solar y tipos de planeta** · en curso en la rama `sthef-sistema-solar`, que sale de la anterior (ver el README):
  - los ocho planetas en el catálogo, con datos de la Planetary Fact Sheet de la NASA: gravedad medida, distancia en minutos luz y el viaje de una misión real;
  - tipos con los cortes de la literatura (3,5 y 6 radios terrestres): Neptuno ya es "Tipo Neptuno" y Saturno, "Gigante";
  - la edad cuenta los años cumplidos (antes redondeaba: 20,6 salía 21).

## Fechas

- **Entrega:** hacia el 21 de diciembre (sin fecha oficial todavía).
- **Código congelado** el 18 (solo arreglos).
- **Ensayo de la demo** el 19 y el 20.
- Cada parte llega a `main` con un pull request que revisa la otra, así que conviene abrirlo uno o dos días antes de su fecha.
