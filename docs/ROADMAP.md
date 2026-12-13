# Hoja de ruta de Space-Passport

Qué hay hecho, dónde está y qué falta. Todo lo que aparece aquí está en GitHub: cada fase tiene su commit y las grandes, su issue y su pull request. Para arrancar el proyecto, mira el [README](../README.md).

**Estado (13 de diciembre de 2026)**
- **La versión mínima de la propuesta está completa**, y además hay seis ampliaciones y varias mejoras de uso. Lo que queda es preparar la entrega.
- `main` tiene todo lo hecho:
  - las fases 0 a 7, con el [PR #2](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/2);
  - las fases 8 y 9 y el README, con el [PR #9](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/9);
  - la gestión de viajeros, con el [PR #11](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/11);
  - la propuesta versión 2, con el [PR #12](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/12);
  - la API de los listados, el gráfico y Postman, con el [PR #13](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/13);
  - el margen del peso y los datos que no son una medida, con el [PR #16](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/16);
  - los tipos de planeta y el sistema solar, con el [PR #17](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/17);
  - el Wrapped de descubrimientos, con el [PR #15](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/15) y el [PR #18](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/18);
  - por qué un planeta no es habitable, con el [PR #20](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/20);
  - el glosario, con el [PR #21](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/21);
  - quitar sellos y ver la ruta desde el MCP, con el [PR #25](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/25);
  - dos arreglos antes de congelar el código, con el [PR #26](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/26);
  - la refactorización, con el [PR #27](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/27);
  - guardar el pasaporte como PNG, con el [PR #28](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/28);
  - la búsqueda por nombre en los listados, con el [PR #29](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/29);
  - las migas de pan, con el [PR #30](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/30);
  - las buenas prácticas de clase, con el [PR #33](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/33);
  - el sistema solar primero al elegir destino, con el [PR #34](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/34).
- 291 pruebas automáticas en verde.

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

### 13 · Margen del peso y datos que no son una medida · [PR #16](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/16)
- **Margen del peso:** cuando la NASA saca la masa del radio, la API da `pesoMinimo` y `pesoMaximo`. Al arrancar, la app aprende una recta masa-radio por cada tipo de planeta con los planetas medidos con precisión y sin límites (`datos/planetas-medidos.csv`), y el margen es lo que se apartan de ella las masas reales.
- **Masas y radios que no son una medida:** se leen la procedencia y los límites de la NASA (`pl_bmassprov`, `pl_bmasselim`, `pl_radelim`). La tarjeta pone ≈, ≥ o ≤ y dice de dónde sale el peso: "con la masa que estima la NASA", "con la masa mínima…", "con la masa máxima…".
- **¿Habitable?:** zona habitable conservadora de Kopparapu et al. (2014), que depende de la temperatura de la estrella. La tarjeta dice "Podría serlo", no "Sí".
- **Dónde:** `prediccion/RegresionLineal`, `ficha/ModeloMasaRadio`, `ficha/Espacio`, `nasa/PlanetaNasa`, `docs/datos/exportar_planetas_medidos.py`.
- **Cómo verlo:** Proxima Cen b en el pasaporte ("≈ 61 kg · con la masa mínima y el radio que da la NASA") y los apartados del README "Masas y radios que no son una medida", "El margen del peso" y "¿Habitable?".

*Commits `0c2533c` y `c6c4cde`.*

### 14 · Tipos de planeta y sistema solar · [PR #17](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/17)
- **Tipos de planeta:** rocoso hasta 1,6 radios terrestres, subneptuno hasta 3,5, tipo Neptuno hasta 6 y gigante desde 6 (Rogers 2015, Fulton et al. 2017, Borucki et al. 2011). Con los cortes de antes, Neptuno salía subneptuno y Saturno, tipo Neptuno.
- **Sistema solar:** el Sol y los ocho planetas se añaden al arrancar, con datos de la Planetary Fact Sheet de la NASA. La tarjeta usa la gravedad medida, la distancia a la Tierra en minutos u horas luz y el viaje de una misión real (Perseverance, 203 días hasta Marte). La Tierra dice "Sí"; Marte, "Podría serlo", con una nota sobre su atmósfera.
- **Arreglos:** la edad cuenta los años cumplidos, una energía pequeña ya no sale "0,00" y el MCP encuentra "Júpiter" aunque lleve tilde.
- **Dónde:** `sistemasolar/SistemaSolar`, `ficha/TipoPlaneta`, `ficha/CalculadoraFicha`, `ruta/Parada`, `static/js/pasaporte.js`.
- **Cómo verlo:** "Elegir destino" → Marte, y el apartado "El sistema solar" del README.

*Commits `013836d` y `bbeaf97`.*

### 15 · Wrapped de descubrimientos · [PR #15](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/15) y [PR #18](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/18)
- **Wrapped:** debajo del gráfico se elige un año y aparecen todos los planetas anunciados ese año, cada uno con su ficha y su curiosidad. Se puede filtrar por mes de publicación, y el gráfico muestra el total al pasar el cursor por cada año.
- **Datos que no son una medida:** como en el pasaporte, la masa y el radio dicen si son una estimación, un mínimo o un límite (≈, ≥ o ≤), y los números salen en español con la precisión del dato.
- **Dónde:** `templates/estadisticas.html`, `nasa/Descubierto`, `service/BusquedaNasaService`.
- **Cómo verlo:** "Estadísticas" → año 2011 → Kepler-22 b, "≤ 9,1 masas terrestres (como mucho)".

*Commits `493b3a0`, `d0de0cb` y `df63fe7`.*

### 16 · Por qué un planeta no es habitable · [PR #20](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/20)
- `Espacio.motivoHabitable` aplica la misma regla y dice por qué: demasiada energía, demasiado poca, demasiado grande para ser rocoso, podría serlo o qué dato falta. `habitable` sale del motivo, así que los dos no se pueden contradecir.
- La ficha, `GET /api/planetas` y el MCP devuelven `motivoHabitable` y los bordes de la zona habitable de su estrella (`zonaHabitable`).
- **Dónde:** `ficha/Espacio`, `ficha/MotivoHabitable`, `ficha/ZonaHabitable`.
- **Cómo verlo:** Teegarden's Star b en "Elegir destino": "demasiada energía: recibe 1,08 veces la de la Tierra, y su zona habitable llega hasta 0,92".

*Commit `ddb6db3`.*

### 17 · Glosario · [PR #21](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/21)
- La página `/glosario`, en el menú y enlazada desde el pasaporte, explica cada dato de la tarjeta con su fuente.
- La página y la herramienta `glosario` del MCP leen las mismas definiciones, que están en un solo sitio.
- **Dónde:** `glosario/Glosario`, `controller/GlosarioController`, `templates/glosario.html`, `mcp/HerramientasMcp`.
- **Cómo verlo:** "Glosario" en el menú.

*Commit `78a127b`.*

### 18 · Quitar sellos y ver la ruta desde el MCP · [PR #25](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/25)
- `quitar_sello` hace lo mismo que el botón "Quitar sello" de la página; está marcada como destructiva, para que la IA pida confirmación.
- `ver_ruta` devuelve el viaje con escalas de la página. Solo lee.
- El MCP pasa a tener 10 herramientas.
- **Dónde:** `mcp/HerramientasMcp`.
- **Cómo verlo:** el paso 7 y la limpieza final de `docs/guion-demo-mcp.md`.

*Commit `c0cf1da`.*

### 19 · Dos arreglos antes de congelar el código · [PR #26](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/26)
- **Planetas importados antes del 12 de diciembre:** al arrancar, la aplicación les pide a la NASA si su masa es un mínimo o un límite, en segundo plano y uno a uno. Sin conexión arranca igual y lo intenta la próxima vez. Kepler-22 b ya sale con "≤ 113 kg".
- **`planetas_del_anio` en el MCP:** da el total del año y los 20 más cercanos. En 2016 son 1.503, y la respuesta pasa a ocupar 9 KB en vez de una lista entera que podía no caberle a la IA. El Wrapped de la página sigue enseñando todos.
- **Dónde:** `config/CompletarProcedenciasAlArrancar`, `service/ImportacionNasaService`, `mcp/HerramientasMcp`.

*Commit `9826cae`.*

### 20 · Refactorización · [PR #27](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/27)
- Nombres más claros (en `RegresionLineal`: `pendiente`, `interseccion`, `residuo`), las estrellas iniciales en un record `EstrellaInicial` y las rectas de `ModeloMasaRadio` en un mapa que no se puede modificar (`Map.copyOf`).
- El archivo de datos de `ModeloMasaRadio` se cierra a mano, sin try-with-resources, como se pide en clase.
- El comentario de por qué la tarjeta dice "Podría serlo" y no "Sí" pasa a estar encima de `textoHabitable`, la función que explica.
- **Dónde:** `config/DatosIniciales`, `ficha/ModeloMasaRadio`, `prediccion/RegresionLineal`, `static/js/pasaporte.js`.

*Commits `cfce3f7` y `45ba8fd`.*

### 21 · Guardar el pasaporte como PNG · [PR #28](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/28)
- El botón "Guardar como PNG" descarga una imagen con todo el pasaporte. Los pasaportes largos se reducen para que quepan todas las tarjetas.
- Usa html-to-image 1.11.13 (licencia MIT), guardada en el proyecto, así que no depende de internet.
- **Dónde:** `static/js/pasaporte.js`, `static/js/vendor/html-to-image-1.11.13/`, `templates/pasaporte.html`.
- **Cómo verlo:** el pasaporte de un viajero con sellos → "Guardar como PNG".

*Commit `f0f9562`.*

### 22 · Búsqueda por nombre en los listados · [PR #29](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/29)
- El campo "Buscar por nombre" filtra las tablas de viajeros, planetas y estrellas mientras se escribe, sin distinguir mayúsculas ni tildes: "jupiter" encuentra "Júpiter".
- **Dónde:** `static/js/busqueda-listado.js` y el fragmento `busquedaListado` de `templates/fragments/layout.html`.
- **Cómo verlo:** "Planetas" en el menú → "jupiter".

*Commits `ae4b927` y `450c9dd`.*

### 23 · Migas de pan · [PR #30](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/30)
- Todas las páginas menos la de inicio dicen dónde estás y dejan volver atrás con un clic: Inicio › Viajeros › Pasaporte de… En el pasaporte, la última miga lleva el nombre del viajero.
- **Dónde:** `controller/MigaNavegacion` y el fragmento `migasNavegacion` de `templates/fragments/layout.html`.

*Commit `0086d2d`.*

### 24 · Buenas prácticas de clase · [PR #33](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/33)
- **Zona declarativa y zona ejecutiva:** en cada método, las variables locales se declaran arriba y después va el código.
- **Bucles:** ninguna variable se declara dentro de un bucle. Los contadores de los `for` siguen en su cabecera.
- En 16 clases de la aplicación y 9 de pruebas. Lo que hace cada método no cambia: solo dónde se declaran sus variables.

*Commits `7330079` y `5b112a9`.*

### 25 · El sistema solar primero al elegir destino · [PR #34](https://github.com/vvillalbamartinez1501-glitch/springboot-space-passport/pull/34)
- En "Elige un planeta de tu catálogo" salen primero los ocho planetas del sistema solar, del más cercano al Sol al más lejano (de Mercurio a Neptuno), y después los exoplanetas por nombre. Las demás listas siguen por nombre.
- **Dónde:** `service/PlanetaService`, `controller/PasaporteController`.
- **Cómo verlo:** "Elegir destino" en el pasaporte.

*Commit `567ca1b`.*

## Lo que falta

**Reparto acordado inicialmente:**
- Sthef: el pasaporte y la importación de la NASA. Hecho.
- Virginia: el Viajero, la API de los listados, el gráfico y Postman. Hecho.
- Entre las dos: el README (hecho) y la presentación.

Las fechas son una propuesta, contando con entregar hacia el 21 de diciembre.

1. **Confirmar con el profesor** si el MCP entra en la entrega · Sthef · hecho
   - El MCP entra: se puede enseñar en la demo.
2. **Presentación y demo** · las dos · presentación hacia el 18 de diciembre
   - La demo de la propuesta: importar un planeta, sellarlo y ver el gráfico; y, como el MCP entra, pedirle algo a la IA.
   - Guion de la parte del MCP, con lo que debería contestar cada paso: [docs/guion-demo-mcp.md](guion-demo-mcp.md).
   - Antes del ensayo, una pasada por la app con todo junto: importar, sellar, guardar el PNG, buscar en los listados y las migas de pan.
3. **Si se vuelve a entregar la propuesta** · Sthef
   - Marcar como hechos los listados, el gráfico y Postman, que en la versión 2 aún salen "en curso".
   - La zona habitable ya no es la de Kasting y otros (1993) con 0,35–1,1, sino la de Kopparapu et al. (2014), que la actualiza y depende de la temperatura de la estrella. Citarla también en la presentación.
   - Contar las seis ampliaciones (fases 13 a 18) y sus fuentes, que están en el README.

**Si sobra tiempo** (ampliaciones de la propuesta, ninguna obligatoria):
- Más gráficos: planetas por método de descubrimiento y por tipo.
- Planeta gemelo y comparador de dos planetas.
- Retoques:
  - el gráfico con los colores de la app;
  - que Postman borre al final el viajero de prueba que crea;
  - el método de descubrimiento del Wrapped en español, como en el pasaporte ("tránsito" en vez de "Transit").

## Fechas

- **Entrega:** hacia el 21 de diciembre (sin fecha oficial todavía).
- **Código congelado** el 18 (solo arreglos).
- **Ensayo de la demo** el 19 y el 20.
- Cada parte llega a `main` con un pull request que revisa la otra, así que conviene abrirlo uno o dos días antes de su fecha.
