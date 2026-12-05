'use strict';

const pagina = document.querySelector('[data-viajero-id]');
const urlPasaporte = `/api/viajeros/${pagina.dataset.viajeroId}/pasaporte`;
const urlSellos = `/api/viajeros/${pagina.dataset.viajeroId}/sellos`;
const urlFichas = `/api/viajeros/${pagina.dataset.viajeroId}/fichas`;
const urlRuta = `/api/viajeros/${pagina.dataset.viajeroId}/ruta`;
const urlNasa = '/api/nasa/planetas';

const plantillaTarjeta = document.getElementById('plantilla-tarjeta');
const plantillaResultado = document.getElementById('plantilla-resultado-nasa');
const plantillaTramo = document.getElementById('plantilla-tramo');
const seccionRuta = pagina.querySelector('[data-ruta]');
const resumenRuta = pagina.querySelector('[data-ruta-resumen]');
const tramosRuta = pagina.querySelector('[data-ruta-tramos]');
const directoRuta = pagina.querySelector('[data-ruta-directo]');
const contenedorSellos = pagina.querySelector('[data-sellos]');
const contenedorVistaPrevia = pagina.querySelector('[data-vista-previa]');
const contenedorResultados = pagina.querySelector('[data-resultados-nasa]');
const mensajeSinSellos = pagina.querySelector('[data-sin-sellos]');
const aviso = pagina.querySelector('[data-aviso]');
const panelDestino = pagina.querySelector('[data-panel-destino]');
const selectorPlaneta = pagina.querySelector('[data-selector-planeta]');
const formularioNasa = pagina.querySelector('[data-formulario-nasa]');
const botonBuscar = pagina.querySelector('[data-boton-buscar]');
const botonImprimirPasaporte = pagina.querySelector('[data-imprimir-pasaporte]');
const nombreViajero = pagina.querySelector('[data-viajero-nombre]');
const datosViajero = pagina.querySelector('[data-viajero-datos]');

const SIN_DATO = '—';
const enteros = new Intl.NumberFormat('es-ES', { maximumFractionDigits: 0 });
const unDecimal = new Intl.NumberFormat('es-ES', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
const dosDecimales = new Intl.NumberFormat('es-ES', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const fechaLarga = new Intl.DateTimeFormat('es-ES', { day: '2-digit', month: 'short', year: 'numeric' });
const fechaNumerica = new Intl.DateTimeFormat('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' });

// La NASA da el método en inglés
const METODOS = {
    'Transit': 'tránsito',
    'Radial Velocity': 'velocidad radial',
    'Imaging': 'imagen directa',
    'Microlensing': 'microlente gravitacional'
};

// Último pasaporte cargado: la vista previa usa sus datos para el talón
let pasaporteActual = null;

// ---------- Formato ----------

function hayDato(valor) {
    return valor !== null && valor !== undefined;
}

function formatear(valor, formato, unidad) {
    if (!hayDato(valor)) {
        return SIN_DATO;
    }
    return `${formato.format(valor)} ${unidad}`;
}

// El texto pequeño de cada casilla solo aparece si existe el dato en el que se basa
function detalle(valor, texto) {
    return hayDato(valor) ? texto : '';
}

// "2026-12-05" → fecha local, sin el desfase de zona horaria de new Date("2026-12-05")
function leerFecha(texto) {
    const [anio, mes, dia] = texto.split('-').map(Number);
    return new Date(anio, mes - 1, dia);
}

function textoHabitable(habitable) {
    if (!hayDato(habitable)) {
        return 'Sin datos';
    }
    return habitable ? 'Sí' : 'No';
}

function textoMetodo(metodo) {
    return METODOS[metodo] ?? metodo;
}

// ---------- Tarjetas ----------

function poner(tarjeta, campo, texto) {
    tarjeta.querySelector(`[data-campo="${campo}"]`).textContent = texto;
}

function rellenarTarjeta(tarjeta, planeta, ficha, pasaporte) {
    poner(tarjeta, 'planeta', planeta.nombre);
    poner(tarjeta, 'estrella', `Estrella ${planeta.estrella}`);

    poner(tarjeta, 'edad', formatear(ficha.edadEnElPlaneta, enteros, 'años'));
    poner(tarjeta, 'edad-detalle',
        detalle(planeta.periodoOrbital, `su año dura ${formatear(planeta.periodoOrbital, unDecimal, 'días')}`));

    poner(tarjeta, 'peso', formatear(ficha.pesoEnElPlaneta, enteros, 'kg'));
    poner(tarjeta, 'peso-detalle',
        detalle(ficha.gravedad, `gravedad ${dosDecimales.format(ficha.gravedad)} veces la terrestre`));

    poner(tarjeta, 'distancia', formatear(ficha.distanciaAniosLuz, unDecimal, 'años luz'));
    poner(tarjeta, 'distancia-detalle', detalle(planeta.distancia, formatear(planeta.distancia, dosDecimales, 'pársecs')));

    poner(tarjeta, 'viaje', formatear(ficha.viajeEnAnios, enteros, 'años'));
    poner(tarjeta, 'viaje-detalle', detalle(ficha.viajeEnAnios, 'a la velocidad de la Voyager 1'));

    poner(tarjeta, 'tipo', ficha.tipo ?? SIN_DATO);
    poner(tarjeta, 'tipo-detalle',
        detalle(planeta.radio, `${dosDecimales.format(planeta.radio)} veces el radio de la Tierra`));

    poner(tarjeta, 'habitable', textoHabitable(ficha.habitable));
    poner(tarjeta, 'habitable-detalle',
        detalle(planeta.energiaRecibida, `recibe ${dosDecimales.format(planeta.energiaRecibida)} veces la energía de la Tierra`));
    tarjeta.querySelector('[data-campo="habitable"]').classList.toggle('si', ficha.habitable === true);

    poner(tarjeta, 'descubierto', planeta.anioDescubrimiento ?? SIN_DATO);
    poner(tarjeta, 'descubierto-detalle', detalle(planeta.metodo, `método de ${textoMetodo(planeta.metodo)}`));

    poner(tarjeta, 'viajero', pasaporte.viajero);
    poner(tarjeta, 'viajero-detalle', `${pasaporte.edad} años · ${formatear(pasaporte.peso, enteros, 'kg')}`);
}

function nuevaTarjeta() {
    return plantillaTarjeta.content.firstElementChild.cloneNode(true);
}

function mostrarBoton(tarjeta, selector, alPulsar) {
    const boton = tarjeta.querySelector(selector);
    boton.hidden = false;
    boton.addEventListener('click', alPulsar);
}

function crearTarjetaSello(sello, pasaporte) {
    const tarjeta = nuevaTarjeta();
    const fecha = leerFecha(sello.fecha);
    rellenarTarjeta(tarjeta, sello.planeta, sello.ficha, pasaporte);

    poner(tarjeta, 'numero', `Sello n.º ${String(sello.id).padStart(4, '0')}`);
    poner(tarjeta, 'fecha', fechaLarga.format(fecha).toUpperCase());
    poner(tarjeta, 'sello-planeta', sello.planeta.nombre);
    poner(tarjeta, 'sello-fecha', fechaNumerica.format(fecha).replaceAll('/', '·'));

    mostrarBoton(tarjeta, '[data-imprimir-tarjeta]', () => imprimirTarjeta(tarjeta));
    mostrarBoton(tarjeta, '[data-quitar-sello]', () => quitarSello(sello.id, sello.planeta.nombre));
    return tarjeta;
}

function crearTarjetaVistaPrevia(vistaPrevia, pasaporte) {
    const tarjeta = nuevaTarjeta();
    tarjeta.classList.add('tarjeta-vista-previa');
    rellenarTarjeta(tarjeta, vistaPrevia.planeta, vistaPrevia.ficha, pasaporte);

    poner(tarjeta, 'numero', 'Vista previa');
    poner(tarjeta, 'fecha', 'Sin sellar');
    tarjeta.querySelector('[data-sello-tinta]').hidden = true;

    mostrarBoton(tarjeta, '[data-sellar-vista]', () => sellar(vistaPrevia.planeta.id, vistaPrevia.planeta.nombre));
    return tarjeta;
}

function pintarPasaporte(pasaporte) {
    pasaporteActual = pasaporte;
    nombreViajero.textContent = `Pasaporte de ${pasaporte.viajero}`;
    datosViajero.textContent = `${pasaporte.edad} años · ${formatear(pasaporte.peso, enteros, 'kg')}`;
    contenedorSellos.replaceChildren(...pasaporte.sellos.map(sello => crearTarjetaSello(sello, pasaporte)));
    mensajeSinSellos.classList.toggle('d-none', pasaporte.sellos.length > 0);
    botonImprimirPasaporte.disabled = pasaporte.sellos.length === 0;
    cargarRuta();
}

// ---------- Viaje con escalas ----------

function ponerEnTramo(elemento, campo, texto) {
    elemento.querySelector(`[data-tramo="${campo}"]`).textContent = texto;
}

function crearTramo(tramo) {
    const elemento = plantillaTramo.content.firstElementChild.cloneNode(true);
    ponerEnTramo(elemento, 'origen', tramo.origen);
    ponerEnTramo(elemento, 'destino', tramo.destino);
    ponerEnTramo(elemento, 'sistemas', `${tramo.sistemaOrigen} → ${tramo.sistemaDestino}`);

    if (tramo.mismoSistema) {
        ponerEnTramo(elemento, 'distancia', 'Mismo sistema estelar');
        ponerEnTramo(elemento, 'viaje', 'sin viaje entre estrellas');
    } else if (!hayDato(tramo.distanciaAniosLuz)) {
        ponerEnTramo(elemento, 'distancia', 'Sin posición en el cielo');
        ponerEnTramo(elemento, 'viaje', 'no se puede calcular');
    } else {
        ponerEnTramo(elemento, 'distancia', formatear(tramo.distanciaAniosLuz, unDecimal, 'años luz'));
        ponerEnTramo(elemento, 'viaje', `${formatear(tramo.viajeEnAnios, enteros, 'años')} de viaje`);
    }
    return elemento;
}

function textoEscalas(escalas) {
    return escalas === 1 ? '1 escala' : `${escalas} escalas`;
}

function textoDirecto(ruta) {
    const destinoFinal = ruta.tramos.at(-1).destino;
    if (ruta.escalas === 0) {
        return `Viaje directo de la Tierra a ${destinoFinal}.`;
    }
    if (!hayDato(ruta.distanciaDirectaAniosLuz) || !hayDato(ruta.distanciaTotalAniosLuz)) {
        return '';
    }
    const veces = ruta.distanciaTotalAniosLuz / ruta.distanciaDirectaAniosLuz;
    return `Directo de la Tierra a ${destinoFinal}: ${formatear(ruta.distanciaDirectaAniosLuz, unDecimal, 'años luz')}. `
        + `Con escalas recorres ${unDecimal.format(veces)} veces esa distancia.`;
}

function pintarRuta(ruta) {
    seccionRuta.classList.toggle('d-none', ruta.tramos.length === 0);
    if (ruta.tramos.length === 0) {
        return;
    }
    tramosRuta.replaceChildren(...ruta.tramos.map(crearTramo));
    resumenRuta.textContent = hayDato(ruta.distanciaTotalAniosLuz)
        ? `${textoEscalas(ruta.escalas)} · ${formatear(ruta.distanciaTotalAniosLuz, unDecimal, 'años luz')}`
            + ` · ${formatear(ruta.viajeTotalEnAnios, enteros, 'años de viaje')}`
        : `${textoEscalas(ruta.escalas)} · falta la posición de alguna estrella para el total`;
    directoRuta.textContent = textoDirecto(ruta);
}

async function cargarRuta() {
    try {
        pintarRuta(await pedir(urlRuta));
    } catch (error) {
        seccionRuta.classList.add('d-none');
    }
}

// ---------- Avisos y peticiones ----------

function mostrarAviso(texto, tipo) {
    aviso.className = `alert alert-${tipo} d-print-none`;
    aviso.textContent = texto;
}

// Los errores de la API llegan en formato ProblemDetail: el mensaje está en "detail"
async function pedir(url, opciones) {
    const respuesta = await fetch(url, opciones);
    if (!respuesta.ok) {
        const problema = await respuesta.json().catch(() => ({}));
        throw new Error(problema.detail ?? `Error ${respuesta.status}`);
    }
    return respuesta.status === 204 ? null : respuesta.json();
}

function enviarJson(url, cuerpo) {
    return pedir(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(cuerpo)
    });
}

// ---------- Pasaporte, vista previa y sellos ----------

async function cargarPasaporte() {
    try {
        pintarPasaporte(await pedir(urlPasaporte));
    } catch (error) {
        nombreViajero.textContent = 'Pasaporte no disponible';
        panelDestino.classList.add('d-none');
        botonImprimirPasaporte.classList.add('d-none');
        mostrarAviso(error.message, 'danger');
    }
}

async function mostrarVistaPrevia(planetaId) {
    if (planetaId === '') {
        contenedorVistaPrevia.replaceChildren();
        return;
    }
    try {
        const vistaPrevia = await pedir(`${urlFichas}/${planetaId}`);
        contenedorVistaPrevia.replaceChildren(crearTarjetaVistaPrevia(vistaPrevia, pasaporteActual));
        contenedorVistaPrevia.scrollIntoView({ behavior: 'smooth', block: 'start' });
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    }
}

async function sellar(planetaId, nombrePlaneta) {
    try {
        pintarPasaporte(await enviarJson(urlSellos, { planetaId }));
        contenedorVistaPrevia.replaceChildren();
        selectorPlaneta.value = '';
        mostrarAviso(`${nombrePlaneta} sellado en tu pasaporte`, 'success');
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    }
}

async function quitarSello(selloId, nombrePlaneta) {
    if (!confirm(`¿Quitar el sello de ${nombrePlaneta}?`)) {
        return;
    }
    try {
        await pedir(`${urlSellos}/${selloId}`, { method: 'DELETE' });
        await cargarPasaporte();
        mostrarAviso(`Sello de ${nombrePlaneta} quitado`, 'success');
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    }
}

function verPlaneta(planetaId) {
    selectorPlaneta.value = String(planetaId);
    mostrarVistaPrevia(selectorPlaneta.value);
}

// ---------- Búsqueda en la NASA ----------

function anadirAlSelector(planeta) {
    if (!selectorPlaneta.querySelector(`option[value="${planeta.id}"]`)) {
        selectorPlaneta.add(new Option(planeta.nombre, planeta.id));
    }
}

function prepararBotonResultado(boton, resultado) {
    if (hayDato(resultado.planetaId)) {
        boton.textContent = 'Ver tarjeta';
        boton.onclick = () => {
            anadirAlSelector({ id: resultado.planetaId, nombre: resultado.nombre });
            verPlaneta(resultado.planetaId);
        };
        return;
    }
    boton.textContent = 'Traer de la NASA';
    boton.onclick = () => traerDeNasa(resultado, boton);
}

function crearResultado(resultado) {
    const elemento = plantillaResultado.content.firstElementChild.cloneNode(true);
    elemento.querySelector('[data-resultado="nombre"]').textContent = resultado.nombre;
    elemento.querySelector('[data-resultado="detalle"]').textContent =
        `Estrella ${resultado.estrella} · descubierto en ${resultado.anioDescubrimiento ?? SIN_DATO}`;
    prepararBotonResultado(elemento.querySelector('[data-resultado="accion"]'), resultado);
    return elemento;
}

function pintarResultados(resultados) {
    if (resultados.length === 0) {
        const vacio = document.createElement('div');
        vacio.className = 'list-group-item text-body-secondary';
        vacio.textContent = 'La NASA no tiene ningún planeta con ese nombre.';
        contenedorResultados.replaceChildren(vacio);
        return;
    }
    contenedorResultados.replaceChildren(...resultados.map(crearResultado));
}

async function buscarEnNasa(evento) {
    evento.preventDefault();
    const texto = formularioNasa.elements.nombre.value.trim();
    botonBuscar.disabled = true;
    botonBuscar.textContent = 'Buscando…';
    try {
        pintarResultados(await pedir(`${urlNasa}?nombre=${encodeURIComponent(texto)}`));
    } catch (error) {
        contenedorResultados.replaceChildren();
        mostrarAviso(error.message, 'danger');
    } finally {
        botonBuscar.disabled = false;
        botonBuscar.textContent = 'Buscar';
    }
}

async function traerDeNasa(resultado, boton) {
    boton.disabled = true;
    boton.textContent = 'Trayendo…';
    try {
        const planeta = await enviarJson(urlNasa, { nombre: resultado.nombre });
        anadirAlSelector(planeta);
        prepararBotonResultado(boton, { ...resultado, planetaId: planeta.id });
        verPlaneta(planeta.id);
        mostrarAviso(`${planeta.nombre} añadido a tu catálogo desde la NASA`, 'success');
    } catch (error) {
        prepararBotonResultado(boton, resultado);
        mostrarAviso(error.message, 'danger');
    } finally {
        boton.disabled = false;
    }
}

// ---------- Imprimir ----------

function imprimirTarjeta(tarjeta) {
    document.body.classList.add('imprimiendo-una');
    tarjeta.classList.add('imprimir');
    window.print();
}

function terminarImpresion() {
    document.body.classList.remove('imprimiendo-una');
    contenedorSellos.querySelector('.imprimir')?.classList.remove('imprimir');
}

// ---------- Inicio ----------

selectorPlaneta.addEventListener('change', () => mostrarVistaPrevia(selectorPlaneta.value));
formularioNasa.addEventListener('submit', buscarEnNasa);
botonImprimirPasaporte.addEventListener('click', () => window.print());
window.addEventListener('afterprint', terminarImpresion);
cargarPasaporte();
