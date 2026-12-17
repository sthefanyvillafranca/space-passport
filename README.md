# Space-Passport

**Tu vida en otro mundo, calculada con datos reales de la NASA.**

Aplicación web y API con Spring Boot, JPA y MySQL. Proyecto de Acceso a Datos, 2.º de DAM, hecho entre dos: [quién hizo qué](#autoras).

![El pasaporte de la viajera de ejemplo, con la tarjeta de embarque a TRAPPIST-1 e](docs/capturas/pasaporte.png)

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
| `/glosario` | Qué significa cada dato de la tarjeta (zona habitable, ≈, ≥, ≤, tipos de planeta, año luz…), cada uno con su fuente |

![Gráfico de planetas descubiertos por año, con 2016 como año récord](docs/capturas/estadisticas.png)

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
| `sistemasolar/` | El Sol y sus ocho planetas con datos de la NASA, que no están en su archivo de exoplanetas (`SistemaSolar`) |
| `glosario/` | Las definiciones de `/glosario` y de la herramienta `glosario` del MCP, en un solo sitio |
| `pasaporte/` | Los datos que se devuelven en JSON |
| `config/`, `exception/` | Arranque, datos iniciales y errores con nombre |

## Qué se guarda y qué se calcula

**Se guarda en MySQL:**
- `estrella` y `planeta`: los datos de la NASA, al traer un planeta. El Sol y sus ocho planetas se añaden al arrancar.
- `viajero`: nombre, fecha de nacimiento y peso.
- `sello`: qué viajero selló qué planeta y cuándo. Es la tabla intermedia de la relación N:M entre viajero y planeta.

**Se calcula cada vez, sin guardarse:** la edad del viajero, su edad y su peso en cada planeta, el margen del peso, la duración del viaje, si el planeta es habitable y la ruta. Así nunca se quedan desactualizados.

**Se aprende al arrancar:** el modelo del margen del peso, con la copia de `src/main/resources/datos/planetas-medidos.csv` (ver abajo).

## Masas y radios que no son una medida

La tarjeta calcula el peso con la masa y el radio de la NASA (peso = masa / radio², en unidades terrestres). Pero no todos son medidas, y la tarjeta no lo esconde. Datos del 12 de diciembre de 2026, tabla `pscomppars`:

| Qué da la NASA | Planetas | Qué significa | En la tarjeta |
|---|---|---|---|
| `pl_bmassprov = "Mass"`, sin límite | 2.266 | masa medida | el número, tal cual |
| `"M-R relationship"` | 3.035 | la NASA la saca del radio con la fórmula de Chen & Kipping (2017) | ≈ · "con la masa que estima la NASA" |
| `"Msini"` o `"Msin(i)/sin(i)"` | 941 | masa mínima: la velocidad radial solo mide masa × sen(inclinación) | ≥ (si el radio es medido) · "con la masa mínima que da la NASA" |
| `pl_bmasselim = 1` | 225 | límite superior: "como mucho", normalmente porque el artículo no llegó a detectar la masa (Kepler-22 b: ≤ 9,1 Tierras) | ≤ · "con la masa máxima que da la NASA" |
| `pl_bmasselim = -1` | 13 | límite inferior | igual que una masa mínima |
| radio `"Calculated Value"` | 1.549 | la NASA lo saca de la masa (de la mínima, si no hay otra: Proxima Cen b) | ≈ · "con el radio que estima la NASA" |
| `pl_radelim = -1` | 5 | radio mínimo: el real es igual o mayor | "con el radio mínimo que da la NASA" |

`"Msin(i)/sin(i)"` divide el mínimo entre el seno de la inclinación, pero en 13 de los 15 planetas que lo tienen esa inclinación no lleva error, porque no está medida: en 11 es 90° justos, y sale el mismo mínimo o casi. Por eso cuenta como mínimo.

Los planetas importados antes de que la aplicación leyera los mínimos y los límites (12 de diciembre de 2026) se completan solos al arrancar, en segundo plano y uno a uno, si hay conexión con la NASA (`CompletarProcedenciasAlArrancar`). Sin conexión, la aplicación arranca igual y lo intenta la próxima vez.

El signo ≥ o ≤ solo aparece cuando lo otro está medido. Si el radio sale de una masa mínima, el sentido depende del planeta: entre 2 y 132 masas terrestres la fórmula de la NASA es radio ∝ masa^0,589, así que más masa da un radio aún mayor y **menos** gravedad. Ahí la tarjeta pone ≈.

## El margen del peso

Cuando la masa sale de un radio medido, la ficha da el peso que sale de la masa de la NASA y además `pesoMinimo` y `pesoMaximo`: entre cuánto y cuánto suele estar el de verdad. Dos planetas del mismo radio pueden tener masas muy distintas, según de qué estén hechos.

Cómo se calcula:

1. Al arrancar, `ModeloMasaRadio` lee 1.305 planetas con masa **y** radio medidos y ajusta, por cada `TipoPlaneta`, una recta `log10(masa) = a + b · log10(radio)` (`RegresionLineal`).
2. De cada recta guarda `sigma`: cuánto se apartan de ella las masas reales. El margen es ×/÷ 10^sigma: hoy ×/÷ 1,48 en los rocosos, 1,66 en los subneptunos, 2,00 en los tipo Neptuno y 2,99 en los gigantes.
3. `CalculadoraFicha` divide y multiplica el peso por ese factor. Por eso el margen no es simétrico en kilos: en Kepler-257 d, 53 kg ÷ 2,00 = 26,6 kg y 53 kg × 2,00 = 106 kg.

Qué planetas entran en el modelo, y por qué:

- **Ningún límite.** "Como mucho 9,1 Tierras" no es una masa. Antes entraban 194 límites contados como medidas: solo con quitarlos, el margen de los rocosos baja de ×/÷ 4,1 a ×/÷ 2,5.
- **Solo medidas precisas:** masa y radio al menos 3 veces mayores que su error, el mismo criterio que Chen & Kipping (2017), los autores de la fórmula que usa la NASA. Si no, el margen mediría sobre todo cuánto fallan las medidas, no cuánto cambian los planetas. Con esto, el de los rocosos baja de ×/÷ 2,5 a ×/÷ 1,5.

Lo hemos comprobado con los propios planetas medidos: la masa real cae dentro del margen alrededor de la masa de la NASA en el 66 % de los rocosos, el 67 % de los subneptunos, el 64 % de los tipo Neptuno y el 68 % de los gigantes. Es lo que se espera de un margen de una sigma (68 %): "suele estar" quiere decir unas dos de cada tres veces.

Dos cosas que no sabemos resolver y preferimos decir:

- En los planetas hasta 6 radios, la masa medida es de mediana un 17–27 % mayor que la que da la fórmula de la NASA para el mismo radio. Puede ser que los planetas más pesados sean más fáciles de medir (un sesgo de selección), pero con estos datos no lo podemos separar de otras causas.
- En los gigantes la diferencia es mayor: la masa medida es de mediana 1,7 veces la de la fórmula. La NASA usa para ellos la rama neptuniana de Chen & Kipping hasta 11,1 radios, y a ese tamaño los planetas reales suelen pesar más de lo que supone esa rama. El margen se sigue cumpliendo en el 68 % de los casos porque es más ancho (×/÷ 2,99).

La edad no lleva margen: el periodo orbital se mide con mucha precisión. Tampoco lo llevan los planetas cuyo radio estima la NASA a partir de la masa (como 51 Peg b), las masas mínimas ni los límites: el modelo ha aprendido la masa a partir de un radio medido, y nada más.

### Los tipos de planeta

Se clasifican por el radio (`TipoPlaneta`): rocoso hasta 1,6 radios terrestres (Rogers 2015), subneptuno hasta 3,5 (Fulton et al. 2017 llaman así a los de 1,75 a 3,5), tipo Neptuno hasta 6 y gigante desde 6 (la clase "Jupiter-size" de Kepler, de 6 a 15 radios, Borucki et al. 2011). Antes los cortes eran 4 y 10, y Neptuno (3,88 radios) salía subneptuno y Saturno (9,45), tipo Neptuno; con los planetas del sistema solar se vio el fallo.

Para regenerar los datos de entrenamiento con el catálogo del día:

```
curl -o pscomppars.csv "https://exoplanetarchive.ipac.caltech.edu/TAP/sync?query=select+pl_name,pl_rade,pl_radeerr1,pl_radeerr2,pl_radelim,pl_bmasse,pl_bmasseerr1,pl_bmasseerr2,pl_bmasselim,pl_bmassprov,pl_rade_reflink+from+pscomppars&format=csv"
python docs/datos/exportar_planetas_medidos.py pscomppars.csv src/main/resources/datos/planetas-medidos.csv
```

Después hay que actualizar los valores esperados de `ModeloMasaRadioTest` y `CalculadoraFichaTest`: están fijados a la copia actual a propósito.

## ¿Habitable?

La tarjeta dice **"Podría serlo"**, no "Sí": ningún exoplaneta se sabe habitable. Quiere decir dos cosas a la vez (`Espacio.habitable`):

1. **Está en la zona habitable de su estrella**, la conservadora de Kopparapu et al. (2014, tabla 1, para un planeta de una masa terrestre). Por dentro, el borde donde el efecto invernadero se desboca y el agua se evapora toda; por fuera, el borde donde ni con mucho CO₂ se evita que se congele. Depende de la temperatura de la estrella: alrededor del Sol va de 0,356 a 1,107 veces la energía que recibe la Tierra, y alrededor de una enana roja de 2.600 K, de 0,223 a 0,913. La luz de una estrella fría es más roja: el planeta la refleja menos y el agua y el CO₂ la absorben mejor, así que se calienta más con la misma energía.
2. **Es de tamaño rocoso:** menos de 1,6 radios terrestres. Por encima, la mayoría no lo son (Rogers 2015, "Most 1.6 Earth-radius planets are not rocky"), y entre 1,5 y 2 radios hay un hueco con la mitad de planetas o menos que a los lados (Fulton et al. 2017). Por eso el "No" de un planeta mayor dice "probablemente no es rocoso".

El ajuste de Kopparapu vale para estrellas de 2.600 a 7.200 K. Fuera de ese rango usamos el borde más cercano: es una aproximación nuestra, porque el artículo no da límites ahí. Afecta a 67 de los 5.879 planetas con energía recibida, entre ellos TRAPPIST-1 (2.566 K). Sin la temperatura de la estrella, la tarjeta dice "Sin datos".

Es el borde prudente. Para planetas que dan siempre la misma cara a una enana roja, los modelos en 3D que cita Kopparapu llevan el borde interior más cerca de la estrella: con ellos, alguno que aquí queda fuera (como Teegarden's Star b, que recibe 1,08 veces la energía de la Tierra alrededor de una estrella de 3.034 K, frente a un borde de 0,92) podría quedar dentro.

### Por qué no es habitable

El servidor no solo dice sí o no: `Espacio.motivoHabitable` dice por qué, y la ficha, `GET /api/planetas` y el MCP lo devuelven como `motivoHabitable`, junto con los bordes de la zona habitable de su estrella (`zonaHabitable`). La tarjeta lo cuenta con palabras. Con los 6.477 planetas de la NASA (12 de diciembre de 2026):

| `motivoHabitable` | Planetas | En la tarjeta, por ejemplo |
|---|---|---|
| `DEMASIADA_ENERGIA` | 5.270 | Teegarden's Star b: "demasiada energía: recibe 1,08 veces la de la Tierra, y su zona habitable llega hasta 0,92" |
| `DEMASIADO_POCA_ENERGIA` | 417 | TRAPPIST-1 h: "demasiado poca energía: recibe 0,14 veces la de la Tierra, y su zona habitable empieza en 0,22" |
| `DEMASIADO_GRANDE` | 165 | Kepler-22 b: "en la zona habitable, pero con 2,10 radios terrestres probablemente no es rocoso" |
| `PODRIA_SERLO` | 20 | TRAPPIST-1 e: "recibe 0,65 veces la energía de la Tierra; su zona habitable va de 0,22 a 0,91" |
| `SIN_ENERGIA`, `SIN_TEMPERATURA_DE_LA_ESTRELLA`, `SIN_RADIO` | 598, 2 y 5 | "la NASA no da…" |

## El sistema solar

Los ocho planetas están en el catálogo desde el arranque (`DatosIniciales`, con los datos de `sistemasolar/SistemaSolar`). NASA Exoplanet Archive no los tiene, porque no son exoplanetas: sus datos salen de la **Planetary Fact Sheet** de la NASA, que la tarjeta cita como fuente. Plutón no está: es un planeta enano desde 2006.

La tarjeta usa la misma física que con un exoplaneta (edad, tipo, ¿habitable?) y solo cambia lo que significa otra cosa:

| Casilla | Exoplaneta | Planeta del sistema solar |
|---|---|---|
| Peso | masa / radio² | la gravedad que mide la NASA, en el ecuador y contando el giro (en Saturno, 0,92 en vez de 1,07) |
| Distancia | años luz hasta su estrella | entre cuánto y cuánto se acerca y se aleja de la Tierra, en minutos u horas luz |
| Duración | a la velocidad de la Voyager 1 en línea recta | lo que tardó una misión real: Perseverance, 203 días hasta Marte; la Voyager 2, 12 años hasta Neptuno |
| ¿Habitable? | la regla | la regla, y la Tierra dice "Sí": es el único planeta que sabemos habitado. Marte cumple la regla y lo dice ("Podría serlo"), con una nota: su atmósfera tiene unas 160 veces menos presión que la de la Tierra |
| Descubierto | año y método | "Prehistoria" para los que se ven a simple vista; Urano, 1781, con telescopio; Neptuno, 1846, predicho con cálculos |

En los tipo Neptuno y los gigantes, la tarjeta añade "sin suelo: en lo alto de su atmósfera": no tienen superficie donde ponerse de pie, y la NASA da su gravedad a 1 bar de presión.

En la ruta, ir de la Tierra a Marte es "mismo sistema estelar": no hay viaje entre estrellas, y un viaje que no sale del sistema solar no se resume como "0 años".

Cada número está citado en `SistemaSolar.java`. `SistemaSolarTest` comprueba que cuadran entre sí: en los rocosos, masa / radio² tiene que dar la gravedad medida, así que un dato mal copiado salta.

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
| GET | `/api/planetas/habitables` | Solo los que podrían ser habitables: en la zona habitable de su estrella y de tamaño rocoso (ver "¿Habitable?") |
| GET | `/api/estadisticas/por-anio` | Planetas descubiertos cada año según la NASA, para el gráfico |

## Colección Postman

Importa `docs/postman/Space-Passport.postman_collection.json` en Postman. Usa la variable `baseUrl` (por defecto `http://localhost:8080`) y ejecuta las peticiones en orden; las pruebas guardan automáticamente los identificadores de viajero, planeta y sello para las llamadas siguientes. Las peticiones que llaman a NASA requieren conexión a Internet.

Los errores llegan como JSON con un campo `detail`: 404 (no existe), 409 (ya está sellado), 400 (datos no válidos) y 503 (la NASA no responde).

## Usarlo desde una IA (MCP)

La aplicación también es un **servidor MCP** en `http://localhost:8080/mcp`: una IA como Claude puede buscar planetas, ver un pasaporte y su ruta, o sellar un planeta y quitar un sello, usando los mismos servicios que la página. La herramienta `glosario` le da las mismas definiciones que la página `/glosario` (están en `glosario/Glosario`), para que explique cada término con las mismas palabras. Con la aplicación arrancada, al abrir el proyecto con Claude Code el archivo `.mcp.json` lo conecta solo. Prueba con: *"Enséñame el pasaporte de la Viajera de ejemplo en Space-Passport"*. Hay un guion de demo, paso a paso y con lo que debería contestar la IA, en [docs/guion-demo-mcp.md](docs/guion-demo-mcp.md).

El proyecto no usa ninguna clave de IA: es la IA la que llama al servidor. Por seguridad, la aplicación solo acepta conexiones desde el propio ordenador.

### Con qué IAs funciona

MCP es un estándar abierto: el servidor no sabe qué IA le habla. Funciona con cualquier programa que hable MCP y **corra en el mismo ordenador** que la aplicación, porque la aplicación solo acepta conexiones desde él (`server.address=127.0.0.1`).

| IA | ¿Funciona? | Cómo |
|---|---|---|
| Claude Code | Sí | Abrir la carpeta del proyecto: el `.mcp.json` lo conecta solo (la primera vez pide aprobarlo) |
| VS Code con Copilot | Sí | Abrir la carpeta: lee el mismo `.mcp.json`. Si no aparece, *Chat: Open Customizations → MCP Servers → Add Server → HTTP* con `http://localhost:8080/mcp`. Según el plan, se puede elegir un modelo de OpenAI |
| Antigravity CLI (Google) | Sí, según su documentación | Es lo que usan las cuentas gratuitas de Google desde el 18 de junio de 2026, en lugar de Gemini CLI. Crear `.agents/mcp_config.json` en la carpeta: `{ "mcpServers": { "space-passport": { "serverUrl": "http://localhost:8080/mcp" } } }` |
| Gemini CLI | Sí, según su documentación | Para cuentas de empresa o con clave de API de Gemini. Crear `.gemini/settings.json` en la carpeta: `{ "mcpServers": { "space-passport": { "httpUrl": "http://localhost:8080/mcp" } } }` |
| Claude Desktop | Sí, con un puente | Necesita Node.js. En `%APPDATA%\Claude\claude_desktop_config.json`: `{ "mcpServers": { "space-passport": { "command": "npx", "args": ["mcp-remote", "http://localhost:8080/mcp"] } } }`. Si no conecta, añadir `"--allow-http"` al final de `args` |
| ChatGPT | No | Se conecta desde los servidores de OpenAI, no desde este ordenador: necesita una URL pública con HTTPS (su ayuda: *"Not directly. ChatGPT connects to remote MCP servers"*). Además, los conectores propios solo están en los planes Business, Enterprise y Edu |

**Por qué no lo abrimos a internet para ChatGPT.** Se podría, con un túnel que publique el servidor. Pero `sellar_planeta` y `quitar_sello` escriben en la base de datos sin pedir contraseña: con el servidor en internet, cualquiera podría sellar, borrar sellos o consultar pasaportes. Por eso la aplicación solo escucha en el propio ordenador.

Para comprobar la conexión con cualquiera de ellas: arrancar la aplicación en el puerto 8080 y preguntar *"¿Qué herramientas de Space-Passport tienes?"*. Tiene que nombrar 10. Con Claude Code está probado; con las demás, los pasos salen de su documentación. Hay instrucciones paso a paso para Claude y para Gemini en [docs/instrucciones-mcp.md](docs/instrucciones-mcp.md).

Fuentes, consultadas el 12 de diciembre de 2026: la documentación de MCP de Claude Code, VS Code, Gemini CLI y Antigravity CLI, el README del paquete `mcp-remote` y el artículo de ayuda de OpenAI *"Developer mode and full MCP connectors in ChatGPT"*.

## Pruebas

```
.\mvnw.cmd test
```

`SpacePassportApplicationTests` necesita MySQL arrancado; el resto no. En GitHub, cada push ejecuta todas las pruebas con una base de datos MariaDB temporal.

## Autoras

Proyecto hecho en equipo por [Sthefany Villafranca](https://github.com/sthefanyvillafranca) y [V. Villalba Martínez](https://github.com/vvillalbamartinez1501-glitch).

| Autora | Su parte |
|---|---|
| **Sthefany Villafranca** | Importación y búsqueda en la NASA, sellos y pasaporte, cálculos de la ficha, ruta entre estrellas, sistema solar, glosario, servidor MCP, integración continua y diseño de la web |
| **V. Villalba Martínez** | Creación del proyecto y del modelo inicial, gestión de viajeros, API de los listados, gráfico y Wrapped de descubrimientos, colección de Postman, exportar a PNG, búsqueda por nombre y migas de pan |

Esta es una copia del repositorio en el que trabajamos las dos. Conserva el historial, con la autora y la fecha de cada commit.

Mi parte (Sthefany) la desarrollé con apoyo de IA (Claude) como herramienta de trabajo. El diseño, las decisiones y la revisión de cada cambio son mías, y puedo explicar por qué está cada pieza.
