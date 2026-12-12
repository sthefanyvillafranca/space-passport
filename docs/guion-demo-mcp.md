# Guion de la demo del MCP

Unos 5 minutos. **La idea que se quiere enseñar:** una IA usa Space-Passport con los mismos datos de la NASA y las mismas reglas que la página, porque llama a los mismos servicios. La IA no se inventa nada: le pregunta al servidor.

Las respuestas esperadas son las de la base de datos de ejemplo, comprobadas el 12 de diciembre de 2026. La IA puede decirlo con otras palabras; lo que importa es que los números salgan del servidor.

## Antes de empezar

1. **Arrancar la aplicación** (desde IntelliJ o con `.\mvnw.cmd spring-boot:run`) y abrir `http://localhost:8080` para comprobar que responde. Tiene que estar en el puerto 8080, que es el que dice `.mcp.json`.
2. **Abrir la carpeta del proyecto con Claude Code.** El archivo `.mcp.json` lo conecta solo; la primera vez puede pedir que se apruebe el servidor.
3. **Comprobar la conexión:** preguntar *"¿Qué herramientas de Space-Passport tienes?"*. Tiene que nombrar 10: `buscar_exoplanetas`, `sorprender`, `planetas_del_anio`, `glosario`, `listar_viajeros`, `ver_pasaporte`, `ver_ruta`, `ver_tarjeta`, `sellar_planeta` y `quitar_sello`.
4. **Sellar solo en el "Pasaporte de prueba"** (id 2), nunca en uno de verdad. Comprobar en `http://localhost:8080/viajeros/2/pasaporte` que Marte no está sellado; si lo está, quitar el sello. Y que la Viajera de ejemplo tiene sus 4 sellos de siempre (paso 2): si tiene alguno más de un ensayo, quitarlo.
5. **Planetas importados antes del 12 de diciembre:** no saben todavía si su masa es un mínimo o un límite, y su tarjeta puede salir sin ≈, ≥ o ≤ (Kepler-22 b sale con 113 kg en vez de "≤ 113 kg"). Se completan solos cuando se vuelven a traer de la NASA, y eso hoy solo lo hacen las herramientas del MCP: pedirle a la IA la tarjeta de cada uno (`ver_tarjeta`). La página no lo hace, porque abre por id los que ya están en el catálogo. Conviene hacerlo antes de la demo.

## La demo, paso a paso

### 1 · ¿Quién viaja?
- **Le dices:** *"¿Qué viajeros hay en Space-Passport?"*
- **Usa:** `listar_viajeros`.
- **Debería contestar:** los viajeros con su id; por ejemplo, la Viajera de ejemplo es el 1 y el Pasaporte de prueba, el 2.
- **Explicas:** la IA no tiene acceso a la base de datos; se lo pregunta al servidor, como haría la página.

### 2 · Un pasaporte
- **Le dices:** *"Enséñame el pasaporte de la Viajera de ejemplo."*
- **Usa:** `ver_pasaporte` con el id 1.
- **Debería contestar:** 4 sellos, TRAPPIST-1 e, Proxima Cen b, HD 189733 b y HAT-P-1 b, cada uno con su edad y su peso allí. En TRAPPIST-1 e: 49 kg, y "podría ser habitable".
- **Explicas:** es el mismo JSON que pinta la página.

### 3 · Por qué no es habitable
- **Le dices:** *"¿Por qué Teegarden's Star b no es habitable? Explícamelo con el glosario."*
- **Usa:** `ver_tarjeta` y `glosario`.
- **Debería contestar:** que recibe demasiada energía: 1,08 veces la de la Tierra, y la zona habitable de su estrella llega hasta 0,92. Y la definición del glosario: el agua se evaporaría (efecto invernadero desbocado).
- **Explicas:** el motivo lo decide el servidor (`motivoHabitable`), y la IA usa las mismas palabras que la página `/glosario`. Recibe casi lo mismo que la Tierra, pero su estrella es más fría y eso ya es demasiado.

### 4 · El año en que naciste
- **Le dices:** *"¿Qué planetas se descubrieron en 2006, el año en que nació la Viajera de ejemplo?"*
- **Usa:** `planetas_del_anio` con 2006.
- **Debería contestar:** 32 planetas. El más cercano es GJ 849 b, a 28,7 años luz, y "su año dura 5,3 años terrestres".
- **Explicas:** estos datos vienen de la NASA en ese momento, no de la base de datos.

### 5 · Sellar un planeta
- **Le dices:** *"Sella Marte en el Pasaporte de prueba."*
- **Usa:** `sellar_planeta` con el id 2 y "Marte".
- **Debería contestar:** el pasaporte con un sello más. En Marte, el Pasaporte de prueba (55 kg) pesaría unos 21 kg (55 × 0,377).
- **Explicas:** esta herramienta sí escribe en la base de datos.

### 6 · Las reglas también valen para la IA
- **Le dices:** *"Vuelve a sellar Marte en el mismo pasaporte."*
- **Debería contestar:** que no se puede: "Marte ya está sellado en este pasaporte".
- **Explicas:** es la misma regla que en la página; la pone el servicio, no la IA.

### 7 · El viaje con escalas
- **Le dices:** *"¿Cómo es el viaje con escalas del Pasaporte de prueba?"*
- **Usa:** `ver_ruta` con el id 2.
- **Debería contestar:** los tramos en el orden en que se sellaron, de la Tierra a Kepler-452 b, de ahí a Kepler-22 b y de vuelta al sistema solar para Marte, con la distancia en años luz y lo que tardaría la Voyager 1 en cada uno.
- **Explicas:** es la misma ruta que "Tu viaje con escalas" de la página, calculada con la posición de cada estrella en el cielo.

### 8 · Cerrar el círculo
- Abrir `http://localhost:8080/viajeros/2/pasaporte` en el navegador: el sello que puso la IA está ahí, con su tarjeta.
- **Frase final:** la página y la IA usan los mismos servicios, así que ven los mismos datos y cumplen las mismas reglas. El proyecto no lleva ninguna clave de IA, y el servidor solo acepta conexiones desde este ordenador.

## Después de la demo

Quitar el sello de Marte del Pasaporte de prueba para poder repetirla. Se le puede pedir a la IA: *"Quita el sello de Marte del Pasaporte de prueba"* (`quitar_sello`). Como borra, la IA debería pedir confirmación antes. También se puede con el botón "Quitar sello" de la página.

## Si algo falla

- **No conecta:** casi siempre la aplicación no está arrancada, o está en otro puerto que no es el 8080.
- **Tarda o falla la NASA:** los pasos 3 y 4 pueden consultarla. Si no hay red, sirven Marte y TRAPPIST-1 e, que están en el catálogo y no la necesitan.
- **La IA usa otra herramienta o lo dice de otra forma:** es normal. Si hace falta, se le pide el nombre de la herramienta: *"usa ver_tarjeta"*.
