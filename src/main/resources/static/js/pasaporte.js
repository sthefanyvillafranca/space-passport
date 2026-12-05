'use strict';

const pagina = document.querySelector('[data-viajero-id]');
const urlPasaporte = `/api/viajeros/${pagina.dataset.viajeroId}/pasaporte`;
const urlSellos = `/api/viajeros/${pagina.dataset.viajeroId}/sellos`;

const plantillaTarjeta = document.getElementById('plantilla-tarjeta');
const contenedorSellos = pagina.querySelector('[data-sellos]');
const mensajeSinSellos = pagina.querySelector('[data-sin-sellos]');
const aviso = pagina.querySelector('[data-aviso]');
const formularioSello = pagina.querySelector('[data-formulario-sello]');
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

function poner(tarjeta, campo, texto) {
    tarjeta.querySelector(`[data-campo="${campo}"]`).textContent = texto;
}

function crearTarjeta(sello, pasaporte) {
    const tarjeta = plantillaTarjeta.content.firstElementChild.cloneNode(true);
    const { planeta, ficha } = sello;
    const fecha = leerFecha(sello.fecha);

    poner(tarjeta, 'numero', `Sello n.º ${String(sello.id).padStart(4, '0')}`);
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
    poner(tarjeta, 'fecha', fechaLarga.format(fecha).toUpperCase());
    poner(tarjeta, 'sello-planeta', planeta.nombre);
    poner(tarjeta, 'sello-fecha', fechaNumerica.format(fecha).replaceAll('/', '·'));

    tarjeta.querySelector('[data-quitar-sello]')
        .addEventListener('click', () => quitarSello(sello.id, planeta.nombre));
    return tarjeta;
}

function pintarPasaporte(pasaporte) {
    nombreViajero.textContent = `Pasaporte de ${pasaporte.viajero}`;
    datosViajero.textContent = `${pasaporte.edad} años · ${formatear(pasaporte.peso, enteros, 'kg')}`;
    contenedorSellos.replaceChildren(...pasaporte.sellos.map(sello => crearTarjeta(sello, pasaporte)));
    mensajeSinSellos.classList.toggle('d-none', pasaporte.sellos.length > 0);
}

function mostrarAviso(texto, tipo) {
    aviso.className = `alert alert-${tipo}`;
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

async function cargarPasaporte() {
    try {
        pintarPasaporte(await pedir(urlPasaporte));
    } catch (error) {
        nombreViajero.textContent = 'Pasaporte no disponible';
        formularioSello.classList.add('d-none');
        mostrarAviso(error.message, 'danger');
    }
}

async function sellar(evento) {
    evento.preventDefault();
    const selector = formularioSello.elements.planetaId;
    const nombrePlaneta = selector.selectedOptions[0].text;
    try {
        const pasaporte = await pedir(urlSellos, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ planetaId: selector.value === '' ? null : Number(selector.value) })
        });
        pintarPasaporte(pasaporte);
        formularioSello.reset();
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

formularioSello.addEventListener('submit', sellar);
cargarPasaporte();
