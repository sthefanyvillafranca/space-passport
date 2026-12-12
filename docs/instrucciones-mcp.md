# Usar Space-Passport desde una IA

Space-Passport es también un **servidor MCP**: una IA puede buscar planetas, ver un pasaporte o sellar un planeta usando los mismos servicios que la página. Aquí están los pasos para conectarla desde **Claude** y desde **Gemini**. En el README hay una tabla con qué otras IAs funcionan y por qué ChatGPT no.

## Antes, con cualquiera de las dos

1. **Arranca la aplicación**, en IntelliJ con ▶ o en una terminal dentro de la carpeta del proyecto:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
2. **Comprueba que responde** abriendo `http://localhost:8080` en el navegador. Tiene que estar en el puerto 8080: es la dirección que tienen apuntada los archivos de configuración.

## Con Claude (Claude Code)

El archivo que lo conecta, `.mcp.json`, ya está en el proyecto.

1. **Abre la carpeta del proyecto con Claude Code**: en la aplicación de escritorio (pestaña Code), o con `claude` en una terminal dentro de la carpeta.
2. **La primera vez, aprueba el servidor** `space-passport` si te lo pide.
3. **Comprueba que está conectado:** *"¿Qué herramientas de Space-Passport tienes?"* Tiene que nombrar 10.
4. **Pídele cosas:** *"Enséñame el pasaporte de la Viajera de ejemplo"*.

## Con Gemini

Desde el 18 de junio de 2026, para las cuentas gratuitas de Google y las de Google One, **Gemini CLI se sustituyó por Antigravity CLI**: lo dice la propia documentación de Gemini CLI. Por eso hay dos caminos.

### Con una cuenta gratuita de Google: Antigravity CLI

1. **Instálalo** desde PowerShell. Es la orden de la documentación oficial de Antigravity:
   ```powershell
   irm https://antigravity.google/cli/install.ps1 | iex
   ```
2. **Comprueba que se ha instalado:**
   ```powershell
   agy --version
   ```
3. **Crea el archivo** `.agents\mcp_config.json` dentro de la carpeta del proyecto, con esto:
   ```json
   { "mcpServers": { "space-passport": { "serverUrl": "http://localhost:8080/mcp" } } }
   ```
4. **Con la aplicación arrancada**, abre una terminal en la carpeta del proyecto y escribe `agy`. La primera vez pregunta el tema de colores, el modo de pantalla y si confías en la carpeta: di que sí.
5. **Escribe `/mcp`** para ver que `space-passport` está conectado.
6. **Comprueba las herramientas:** *"¿Qué herramientas de Space-Passport tienes?"* Tiene que nombrar 10.

### Con Gemini CLI (cuentas de empresa, o con una clave de API de Gemini)

1. **Instálalo.** Necesita Node.js 20 o más:
   ```powershell
   npm install -g @google/gemini-cli
   ```
2. **Crea el archivo** `.gemini\settings.json` dentro de la carpeta del proyecto, con esto:
   ```json
   { "mcpServers": { "space-passport": { "httpUrl": "http://localhost:8080/mcp" } } }
   ```
3. **Con la aplicación arrancada**, abre una terminal en la carpeta del proyecto y escribe `gemini`. La primera vez te pide cómo entrar: con tu cuenta de Google, con una clave de API de Gemini o con Vertex AI.
4. **Escribe `/mcp`** para ver los servidores y sus herramientas.
5. **Comprueba las herramientas:** *"¿Qué herramientas de Space-Passport tienes?"* Tiene que nombrar 10.

Los dos archivos dicen lo mismo con distintas palabras. Antigravity usa `serverUrl` y no acepta `httpUrl`; Gemini CLI usa `httpUrl`.

## Si no conecta

- **Casi siempre, la aplicación no está arrancada**, o está en otro puerto que no es el 8080.
- **La carpeta no es de confianza:** Antigravity pregunta al arrancar si confías en la carpeta; sin eso, puede no leer su configuración.
- **La IA está en otro ordenador o en la web:** no puede conectarse. La aplicación solo acepta conexiones desde el mismo ordenador, por seguridad (ver el README).

## Qué está probado

- **Claude Code:** probado con la aplicación arrancada el 12 de diciembre de 2026. Se conecta y ofrece las herramientas (eran 8 entonces; ahora son 10).
- **Antigravity CLI y Gemini CLI:** los pasos salen de su documentación oficial, consultada el 12 de diciembre de 2026, pero no se han probado en este ordenador. Ninguna de las dos documentaciones trae un ejemplo con `localhost`.

Fuentes:
- Claude Code: https://code.claude.com/docs/en/mcp
- Gemini CLI: https://www.geminicli.com/docs/get-started/installation y https://github.com/google-gemini/gemini-cli/blob/main/docs/tools/mcp-server.md
- Antigravity CLI: https://antigravity.google/docs/getting-started?tab=cli y https://antigravity.google/docs/mcp/
