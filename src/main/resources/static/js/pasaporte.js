'use strict';

const pagina = document.querySelector('[data-viajero-id]');
const urlViajero = `/api/viajeros/${pagina.dataset.viajeroId}`;
const urlPasaporte = `${urlViajero}/pasaporte`;
const urlSellos = `${urlViajero}/sellos`;
const urlFichas = `${urlViajero}/fichas`;
const urlRuta = `${urlViajero}/ruta`;
const urlNasa = '/api/nasa/planetas';
const urlAzar = `${urlNasa}/aleatorio`;
const urlDescubiertos = `${urlNasa}/descubiertos`;

const plantillaTarjeta = document.getElementById('plantilla-tarjeta');
const plantillaResultado = document.getElementById('plantilla-resultado-nasa');
const plantillaTramo = document.getElementById('plantilla-tramo');
const plantillaDescubierto = document.getElementById('plantilla-descubierto');
const navPestanas = pagina.querySelector('[data-pestanas]');
const pestanas = pagina.querySelectorAll('[data-pestana]');
const paneles = pagina.querySelectorAll('[data-panel]');
const contadorSellos = pagina.querySelector('[data-contador-sellos]');
const botonIrADestino = pagina.querySelector('[data-ir-a-destino]');
const seccionRuta = pagina.querySelector('[data-ruta]');
const tituloRuta = pagina.querySelector('[data-ruta-titulo]');
const resumenRuta = pagina.querySelector('[data-ruta-resumen]');
const tramosRuta = pagina.querySelector('[data-ruta-tramos]');
const directoRuta = pagina.querySelector('[data-ruta-directo]');
const contenedorSellos = pagina.querySelector('[data-sellos]');
const contenedorVistaPrevia = pagina.querySelector('[data-vista-previa]');
const contenedorResultados = pagina.querySelector('[data-resultados-nasa]');
const mensajeSinSellos = pagina.querySelector('[data-sin-sellos]');
const aviso = pagina.querySelector('[data-aviso]');
const cajaAviso = pagina.querySelector('[data-aviso-caja]');
const avisoEstado = pagina.querySelector('[data-aviso-estado]');
const avisoError = pagina.querySelector('[data-aviso-error]');
const botonCerrarAviso = pagina.querySelector('[data-aviso-cerrar]');
const panelDestino = pagina.querySelector('[data-panel-destino]');
const selectorPlaneta = pagina.querySelector('[data-selector-planeta]');
const formularioNasa = pagina.querySelector('[data-formulario-nasa]');
const botonBuscar = pagina.querySelector('[data-boton-buscar]');
const botonImprimirPasaporte = pagina.querySelector('[data-imprimir-pasaporte]');
const botonGuardarPng = pagina.querySelector('[data-guardar-png]');
const cabeceraPasaporte = pagina.querySelector('[data-cabecera-pasaporte]');
const nombreViajero = pagina.querySelector('[data-viajero-nombre]');
const migaActual = pagina.querySelector('[data-miga-actual]');
const datosViajero = pagina.querySelector('[data-viajero-datos]');
const botonAzar = pagina.querySelector('[data-boton-azar]');
const textoAzar = pagina.querySelector('[data-texto-azar]');
const botonesDestacados = pagina.querySelectorAll('[data-destacado]');
const seccionDescubiertos = pagina.querySelector('[data-descubiertos]');
const anioDescubiertos = pagina.querySelector('[data-descubiertos-anio]');
const resumenDescubiertos = pagina.querySelector('[data-descubiertos-resumen]');
const listaDescubiertos = pagina.querySelector('[data-descubiertos-lista]');

const SIN_DATO = '—';
const enteros = new Intl.NumberFormat('es-ES', { maximumFractionDigits: 0 });
const unDecimal = new Intl.NumberFormat('es-ES', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
const dosDecimales = new Intl.NumberFormat('es-ES', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const fechaLarga = new Intl.DateTimeFormat('es-ES', { day: '2-digit', month: 'short', year: 'numeric' });
const fechaNumerica = new Intl.DateTimeFormat('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' });

// La NASA da el método en inglés; estos son los 11 que usa
const METODOS = {
    'Transit': 'tránsito',
    'Radial Velocity': 'velocidad radial',
    'Microlensing': 'microlente gravitacional',
    'Imaging': 'imagen directa',
    'Transit Timing Variations': 'variaciones en el tiempo de tránsito',
    'Eclipse Timing Variations': 'variaciones en el tiempo de los eclipses',
    'Orbital Brightness Modulation': 'modulación del brillo orbital',
    'Astrometry': 'astrometría',
    'Pulsar Timing': 'cronometraje de púlsares',
    'Pulsation Timing Variations': 'variaciones en el tiempo de pulsación',
    'Disk Kinematics': 'cinemática del disco'
};

// Sin tildes, en español y en inglés: la NASA no los tiene en su archivo de exoplanetas; los ocho planetas
// están en el catálogo (SistemaSolar en Java) y Plutón no, porque es un planeta enano
const SISTEMA_SOLAR = new Set([
    'mercurio', 'mercury', 'venus', 'tierra', 'earth', 'marte', 'mars', 'jupiter', 'saturno', 'saturn',
    'urano', 'uranus', 'neptuno', 'neptune', 'pluton', 'pluto'
]);

// Los primeros exoplanetas confirmados: PSR B1257+12 c y d
const PRIMER_ANIO_EXOPLANETAS = 1992;

// El servidor rechaza las búsquedas más cortas
const MINIMO_BUSQUEDA = 3;

const MARCA_SELLADO = '✓ en tu pasaporte';

const TECLAS_PESTANAS = ['ArrowLeft', 'ArrowRight', 'Home', 'End'];

// Los avisos de éxito e información se cierran solos; los de error esperan a que los cierres
const DURACION_AVISO_MS = 5000;

// Último pasaporte cargado: la vista previa usa sus datos para el talón
let pasaporteActual = null;

// Planeta de la última vista previa pedida: si llega después la respuesta de una anterior, se descarta
let vistaPreviaPedida = '';

// Cada sello o sello quitado vuelve a pedir la ruta: solo se pinta la respuesta de la última petición
let rutasPedidas = 0;
let rutaPendiente = null;
let guardandoPng = false;

// Vista previa en pantalla: se vuelve a pintar cuando cambia el pasaporte
let vistaPreviaActual = null;

let temporizadorAviso = null;

// La NASA solo se consulta la primera vez que se abre la sección del año en que naciste
let descubiertosCargados = false;

// Al imprimir, la ruta se abre para que salga en el papel; después vuelve a como estaba
let rutaAbiertaAntesDeImprimir = false;

// ---------- Pestañas ----------

// Solo la pestaña activa entra en el recorrido del tabulador; a la otra se llega con las flechas
function marcarPestana(pestana, activa) {
    pestana.classList.toggle('active', activa);
    pestana.setAttribute('aria-selected', String(activa));
    pestana.tabIndex = activa ? 0 : -1;
}

function pestanaLlamada(nombre) {
    return navPestanas.querySelector(`[data-pestana="${nombre}"]`);
}

function mostrarPestana(nombre) {
    const enfocado = document.activeElement;
    pestanas.forEach(pestana => marcarPestana(pestana, pestana.dataset.pestana === nombre));
    paneles.forEach(panel => {
        panel.hidden = panel.dataset.panel !== nombre;
    });
    // Un elemento oculto no puede tener el foco: pasa a la pestaña que se acaba de abrir
    if (enfocado?.closest('[data-panel][hidden]')) {
        pestanaLlamada(nombre).focus({ preventScroll: true });
    }
}

// Desde la última pestaña, → vuelve a la primera; desde la primera, ← va a la última
function indicePestanaSiguiente(tecla, actual) {
    const ultima = pestanas.length - 1;
    if (tecla === 'Home') {
        return 0;
    }
    if (tecla === 'End') {
        return ultima;
    }
    if (tecla === 'ArrowLeft') {
        return actual === 0 ? ultima : actual - 1;
    }
    return actual === ultima ? 0 : actual + 1;
}

function moverEntrePestanas(evento) {
    const actual = Array.from(pestanas).indexOf(evento.target.closest('[data-pestana]'));
    if (actual === -1 || !TECLAS_PESTANAS.includes(evento.key)) {
        return;
    }
    evento.preventDefault();
    const siguiente = pestanas[indicePestanaSiguiente(evento.key, actual)];
    mostrarPestana(siguiente.dataset.pestana);
    siguiente.focus();
}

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

function textoAnios(anios) {
    return anios === 1 ? '1 año' : `${anios} años`;
}

// "2026-12-05" → fecha local, sin el desfase de zona horaria de new Date("2026-12-05")
function leerFecha(texto) {
    const [anio, mes, dia] = texto.split('-').map(Number);
    return new Date(anio, mes - 1, dia);
}

function textoFechaLarga(fecha) {
    return fechaLarga.format(fecha).toUpperCase();
}

// Como en la Tierra, la edad cuenta los años cumplidos: con 20,6 años tienes 20, no 21. Por debajo de 10, con un
// decimal (también sin redondear hacia arriba), para que en Saturno no salga "0 años" ni, redondeando, "1 años"
function textoEdad(edad) {
    if (!hayDato(edad)) {
        return SIN_DATO;
    }
    if (edad < 10) {
        return `${unDecimal.format(Math.floor(edad * 10) / 10)} años`;
    }
    return `${enteros.format(Math.floor(edad))} años`;
}

// En la zona habitable y de tamaño rocoso no quiere decir que haya vida, ni agua, ni aire: solo que podría.
// Ningún exoplaneta se sabe habitable, así que "Sí" sería decir más de lo que se sabe.
// La Tierra es la excepción: el único planeta que sabemos habitado
function textoHabitable(ficha) {
    if (ficha.sistemaSolar?.habitado === true) {
        return 'Sí';
    }
    if (!hayDato(ficha.habitable)) {
        return 'Sin datos';
    }
    return ficha.habitable ? 'Podría serlo' : 'No';
}

// El servidor decide por qué (motivoHabitable, en Espacio.java); aquí solo se cuenta con palabras.
// La zona habitable depende de la estrella: por eso se dice dónde empieza o acaba la suya, no la de la Tierra.
// Por encima de 1,6 radios terrestres la mayoría de los planetas no son rocosos (Rogers 2015): "probablemente", no "seguro".
// Del sistema solar se sabe más que la regla: la Tierra está habitada y Marte casi no tiene atmósfera
function detalleHabitable(planeta, ficha) {
    const solar = ficha.sistemaSolar;
    if (solar?.habitado === true) {
        return 'el único planeta que sabemos habitado';
    }
    if (hayDato(solar?.notaHabitable)) {
        return solar.notaHabitable;
    }
    const energia = hayDato(planeta.energiaRecibida) ? textoEnergia(planeta.energiaRecibida) : SIN_DATO;
    const zona = ficha.zonaHabitable;
    switch (ficha.motivoHabitable) {
        case 'DEMASIADA_ENERGIA':
            return `demasiada energía: recibe ${energia} veces la de la Tierra, y su zona habitable `
                + `llega hasta ${textoEnergia(zona.hasta)}`;
        case 'DEMASIADO_POCA_ENERGIA':
            return `demasiado poca energía: recibe ${energia} veces la de la Tierra, y su zona habitable `
                + `empieza en ${textoEnergia(zona.desde)}`;
        case 'DEMASIADO_GRANDE':
            return `en la zona habitable, pero con ${dosDecimales.format(planeta.radio)} radios terrestres `
                + 'probablemente no es rocoso';
        case 'PODRIA_SERLO':
            return `recibe ${energia} veces la energía de la Tierra; su zona habitable va `
                + `de ${textoEnergia(zona.desde)} a ${textoEnergia(zona.hasta)}`;
        case 'SIN_ENERGIA':
            return 'la NASA no da la energía que recibe';
        case 'SIN_TEMPERATURA_DE_LA_ESTRELLA':
            return 'la NASA no da la temperatura de su estrella';
        case 'SIN_RADIO':
            return 'en la zona habitable, pero la NASA no da su radio';
        default:
            return '';
    }
}

// Con dos decimales, Neptuno (0,0011) saldría "0,00": como si no le llegara nada. Por debajo de 0,1, dos cifras
const dosCifras = new Intl.NumberFormat('es-ES', { maximumSignificantDigits: 2 });

function textoEnergia(energia) {
    return energia < 0.1 ? dosCifras.format(energia) : dosDecimales.format(energia);
}

// Qué es la masa: un límite (máxima o mínima) dice más que "estimada", así que va primero
function claseMasa(planeta) {
    if (planeta.masaMaxima === true) {
        return 'maxima';
    }
    if (planeta.masaMinima === true) {
        return 'minima';
    }
    return planeta.masaEstimada === true ? 'estimada' : null;
}

function claseRadio(planeta) {
    if (planeta.radioMinimo === true) {
        return 'minimo';
    }
    return planeta.radioEstimado === true ? 'estimado' : null;
}

// Peso = masa / radio²: más masa, más peso; más radio, menos. Solo se puede dar un sentido cuando lo otro está
// medido: con masa máxima y radio medido, el peso real es igual o menor; con masa mínima, igual o mayor.
// En cualquier otro caso, ≈ (por ejemplo, si el radio sale de una masa mínima, el sentido depende del planeta)
function signoPeso(planeta) {
    const masa = claseMasa(planeta);
    const radioMedido = planeta.radioEstimado === false;
    if (masa === 'maxima' && radioMedido) {
        return '≤';
    }
    if (masa === 'minima' && radioMedido) {
        return '≥';
    }
    if (claseRadio(planeta) === 'minimo' && planeta.masaEstimada === false) {
        return '≤';
    }
    return '≈';
}

// pesoEstimado: la masa o el radio no son una medida (los estima la NASA o son un límite)
function textoPeso(planeta, ficha) {
    const peso = formatear(ficha.pesoEnElPlaneta, enteros, 'kg');
    return ficha.pesoEstimado === true && hayDato(ficha.pesoEnElPlaneta) ? `${signoPeso(planeta)} ${peso}` : peso;
}

const NOMBRES_MASA = {estimada: 'la masa', minima: 'la masa mínima', maxima: 'la masa máxima'};
const NOMBRES_RADIO = {estimado: 'el radio', minimo: 'el radio mínimo'};

// Lo que la NASA calcula, lo "estima". Un mínimo o un máximo no lo calcula ella: sale de un artículo que solo
// pudo acotar el valor, y la NASA lo "da". Si hay de las dos cosas, "da", que vale para las dos
function motivoPesoEstimado(planeta) {
    const masa = claseMasa(planeta);
    const radio = claseRadio(planeta);
    const partes = [NOMBRES_MASA[masa], NOMBRES_RADIO[radio]].filter(Boolean);
    const soloEstimaciones = (masa ?? 'estimada') === 'estimada' && (radio ?? 'estimado') === 'estimado';
    return `con ${partes.join(' y ')} que ${soloEstimaciones ? 'estima' : 'da'} la NASA`;
}

// Los tipo Neptuno y los gigantes no tienen suelo: el peso es el que marcaría la báscula en lo alto de su atmósfera
// (en el sistema solar, la NASA da la gravedad a 1 bar de presión)
const SIN_SUELO = ['Tipo Neptuno', 'Gigante gaseoso'];

function detallePeso(planeta, ficha) {
    if (!hayDato(ficha.gravedad)) {
        return '';
    }
    const gravedad = `${dosDecimales.format(ficha.gravedad)} veces la terrestre`;
    const texto = ficha.pesoEstimado === true
        ? `gravedad ≈ ${gravedad} · ${motivoPesoEstimado(planeta)}`
        : `gravedad ${gravedad}`;
    return SIN_SUELO.includes(ficha.tipo) ? `${texto} · sin suelo: en lo alto de su atmósfera` : texto;
}

const MINUTOS_POR_HORA = 60;
const DIAS_POR_ANIO = 365.25;

// Hasta 2 horas, en minutos luz; a partir de ahí, en horas luz (Neptuno está a más de 4)
function textoTiempoLuz(minimo, maximo) {
    if (maximo < 2 * MINUTOS_POR_HORA) {
        return `${unDecimal.format(minimo)}–${unDecimal.format(maximo)} min luz`;
    }
    return `${unDecimal.format(minimo / MINUTOS_POR_HORA)}–${unDecimal.format(maximo / MINUTOS_POR_HORA)} h luz`;
}

// En el sistema solar no hay años luz que valgan: la distancia a la Tierra cambia según dónde esté cada una en su órbita
function textoDistancia(planeta, ficha) {
    const solar = ficha.sistemaSolar;
    if (!solar) {
        return formatear(ficha.distanciaAniosLuz, unDecimal, 'años luz');
    }
    return solar.esLaTierra
        ? 'Estás aquí'
        : textoTiempoLuz(solar.distanciaMinimaMinutosLuz, solar.distanciaMaximaMinutosLuz);
}

function detalleDistancia(planeta, ficha) {
    const solar = ficha.sistemaSolar;
    if (!solar) {
        return detalle(planeta.distancia, formatear(planeta.distancia, dosDecimales, 'pársecs'));
    }
    if (solar.esLaTierra) {
        return '';
    }
    return `de ${enteros.format(solar.distanciaMinimaMillonesKm)} a ${enteros.format(solar.distanciaMaximaMillonesKm)}`
        + ' millones de km, según las órbitas';
}

// Dentro del sistema solar, lo que tardó una misión de verdad; las naves no van en línea recta
function textoViaje(ficha) {
    const solar = ficha.sistemaSolar;
    if (!solar) {
        return formatear(ficha.viajeEnAnios, enteros, 'años');
    }
    if (!hayDato(solar.diasDeViaje)) {
        return SIN_DATO;
    }
    return solar.diasDeViaje < 2 * DIAS_POR_ANIO
        ? `${enteros.format(solar.diasDeViaje)} días`
        : `${unDecimal.format(solar.diasDeViaje / DIAS_POR_ANIO)} años`;
}

function detalleViaje(ficha) {
    const solar = ficha.sistemaSolar;
    if (!solar) {
        return detalle(ficha.viajeEnAnios, 'a la velocidad de la Voyager 1');
    }
    if (solar.esLaTierra) {
        return 'ya estás en ella';
    }
    return `lo que tardó ${solar.mision} en ${solar.accionMision} (${solar.anioSalida}–${solar.anioLlegada})`;
}

function textoDescubierto(planeta, ficha) {
    const solar = ficha.sistemaSolar;
    if (solar?.esLaTierra) {
        return SIN_DATO;
    }
    return planeta.anioDescubrimiento ?? (solar ? 'Prehistoria' : SIN_DATO);
}

function detalleDescubierto(planeta, ficha) {
    if (ficha.sistemaSolar) {
        return ficha.sistemaSolar.descubrimiento;
    }
    return detalle(planeta.metodo, `método de ${textoMetodo(planeta.metodo)}`);
}

function detalleTipo(planeta) {
    if (!hayDato(planeta.radio)) {
        return '';
    }
    const radio = `${dosDecimales.format(planeta.radio)} veces el radio de la Tierra`;
    if (planeta.radioMinimo === true) {
        return `≥ ${radio} (como poco)`;
    }
    return planeta.radioEstimado === true ? `≈ ${radio} (estimado)` : radio;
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

    poner(tarjeta, 'edad', textoEdad(ficha.edadEnElPlaneta));
    poner(tarjeta, 'edad-detalle',
        detalle(planeta.periodoOrbital, `su año dura ${formatear(planeta.periodoOrbital, unDecimal, 'días')}`));

    poner(tarjeta, 'peso', textoPeso(planeta, ficha));
    poner(tarjeta, 'peso-detalle', detallePeso(planeta, ficha));

    poner(tarjeta, 'distancia', textoDistancia(planeta, ficha));
    poner(tarjeta, 'distancia-detalle', detalleDistancia(planeta, ficha));

    poner(tarjeta, 'viaje', textoViaje(ficha));
    poner(tarjeta, 'viaje-detalle', detalleViaje(ficha));

    poner(tarjeta, 'tipo', ficha.tipo ?? SIN_DATO);
    poner(tarjeta, 'tipo-detalle', detalleTipo(planeta));

    poner(tarjeta, 'habitable', textoHabitable(ficha));
    poner(tarjeta, 'habitable-detalle', detalleHabitable(planeta, ficha));
    tarjeta.querySelector('[data-campo="habitable"]').classList.toggle('si', ficha.habitable === true);

    poner(tarjeta, 'descubierto', textoDescubierto(planeta, ficha));
    poner(tarjeta, 'descubierto-detalle', detalleDescubierto(planeta, ficha));

    poner(tarjeta, 'fuente', ficha.sistemaSolar ? 'Planetary Fact Sheet' : 'Exoplanet Archive');

    poner(tarjeta, 'viajero', pasaporte.viajero);
    poner(tarjeta, 'viajero-detalle', `${pasaporte.edad} años · ${formatear(pasaporte.peso, enteros, 'kg')}`);
}

function nuevaTarjeta() {
    return plantillaTarjeta.content.firstElementChild.cloneNode(true);
}

// alPulsar recibe el botón para poder desactivarlo mientras dura la petición
function mostrarBoton(tarjeta, selector, alPulsar) {
    const boton = tarjeta.querySelector(selector);
    boton.hidden = false;
    boton.addEventListener('click', () => alPulsar(boton));
}

// numero: posición del sello en el viaje, empezando por 1
function crearTarjetaSello(sello, numero, pasaporte) {
    const tarjeta = nuevaTarjeta();
    const fecha = leerFecha(sello.fecha);
    rellenarTarjeta(tarjeta, sello.planeta, sello.ficha, pasaporte);

    poner(tarjeta, 'numero', `Sello n.º ${numero}`);
    poner(tarjeta, 'fecha', textoFechaLarga(fecha));
    poner(tarjeta, 'sello-planeta', sello.planeta.nombre);
    poner(tarjeta, 'sello-fecha', fechaNumerica.format(fecha).replaceAll('/', '·'));

    mostrarBoton(tarjeta, '[data-imprimir-tarjeta]', () => imprimirTarjeta(tarjeta));
    mostrarBoton(tarjeta, '[data-quitar-sello]', boton => quitarSello(sello.id, sello.planeta.nombre, boton));
    return tarjeta;
}

function prepararParaSellar(tarjeta, planeta) {
    poner(tarjeta, 'numero', 'Vista previa');
    poner(tarjeta, 'fecha', 'Sin sellar');
    mostrarBoton(tarjeta, '[data-sellar-vista]', boton => sellar(planeta.id, planeta.nombre, boton));
}

// El servidor no deja sellar dos veces el mismo planeta
function marcarYaSellada(tarjeta, sello) {
    poner(tarjeta, 'numero', 'Ya en tu pasaporte');
    poner(tarjeta, 'fecha', textoFechaLarga(leerFecha(sello.fecha)));
}

function crearTarjetaVistaPrevia(vistaPrevia, pasaporte) {
    const tarjeta = nuevaTarjeta();
    const sello = buscarSello(pasaporte, vistaPrevia.planeta.id);
    tarjeta.classList.add('tarjeta-vista-previa');
    rellenarTarjeta(tarjeta, vistaPrevia.planeta, vistaPrevia.ficha, pasaporte);
    tarjeta.querySelector('[data-sello-tinta]').hidden = true;

    if (sello === undefined) {
        prepararParaSellar(tarjeta, vistaPrevia.planeta);
    } else {
        marcarYaSellada(tarjeta, sello);
    }
    return tarjeta;
}

function pintarPasaporte(pasaporte) {
    pasaporteActual = pasaporte;
    const titulo = `Pasaporte de ${pasaporte.viajero}`;
    nombreViajero.textContent = titulo;
    migaActual.textContent = titulo;
    datosViajero.textContent = `${pasaporte.edad} años · ${formatear(pasaporte.peso, enteros, 'kg')}`;
    // Los sellos llegan en el orden del viaje, el mismo de la ruta
    contenedorSellos.replaceChildren(
        ...pasaporte.sellos.map((sello, indice) => crearTarjetaSello(sello, indice + 1, pasaporte)));
    mensajeSinSellos.classList.toggle('d-none', pasaporte.sellos.length > 0);
    contadorSellos.textContent = pasaporte.sellos.length;
    botonImprimirPasaporte.disabled = pasaporte.sellos.length === 0;
    botonGuardarPng.disabled = guardandoPng || pasaporte.sellos.length === 0;
    marcarSellados();
    repintarVistaPrevia();
    rutaPendiente = cargarRuta();
}

// Los sellos van en orden de viaje: el recién sellado es el último
function mostrarUltimoSello() {
    contenedorSellos.lastElementChild?.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

// ---------- Planetas ya sellados ----------

function buscarSello(pasaporte, planetaId) {
    return pasaporte.sellos.find(sello => sello.planeta.id === planetaId);
}

// Los destacados solo conocen el nombre del planeta, no su id
function selladoPorNombre(nombre) {
    const buscado = nombre.toLowerCase();
    return pasaporteActual.sellos.some(sello => sello.planeta.nombre.toLowerCase() === buscado);
}

function marcarOpcion(opcion) {
    const sellado = buscarSello(pasaporteActual, Number(opcion.value)) !== undefined;
    opcion.textContent = sellado ? `${opcion.dataset.nombre} · ${MARCA_SELLADO}` : opcion.dataset.nombre;
}

function marcarDestacado(boton) {
    boton.querySelector('[data-marca-sellado]').hidden = !selladoPorNombre(boton.dataset.destacado);
}

function marcarSellados() {
    selectorPlaneta.querySelectorAll('option[data-nombre]').forEach(marcarOpcion);
    botonesDestacados.forEach(marcarDestacado);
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
    if (escalas === 0) {
        return 'Viaje directo';
    }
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

// 0 años luz en total solo pasa si todo el viaje se queda en el sistema solar: ahí no hay viaje entre estrellas,
// y "0 años de viaje" sería falso (Perseverance tardó 203 días en llegar a Marte)
function textoResumenRuta(ruta) {
    if (!hayDato(ruta.distanciaTotalAniosLuz)) {
        return `${textoEscalas(ruta.escalas)} · falta la posición de alguna estrella para el total`;
    }
    if (ruta.distanciaTotalAniosLuz === 0) {
        return `${textoEscalas(ruta.escalas)} · sin salir del sistema solar`;
    }
    return `${textoEscalas(ruta.escalas)} · ${formatear(ruta.distanciaTotalAniosLuz, unDecimal, 'años luz')}`
        + ` · ${formatear(ruta.viajeTotalEnAnios, enteros, 'años de viaje')}`;
}

function pintarRuta(ruta) {
    seccionRuta.classList.toggle('d-none', ruta.tramos.length === 0);
    if (ruta.tramos.length === 0) {
        return;
    }
    tramosRuta.replaceChildren(...ruta.tramos.map(crearTramo));
    tituloRuta.textContent = ruta.escalas === 0 ? 'Tu viaje' : 'Tu viaje con escalas';
    resumenRuta.textContent = textoResumenRuta(ruta);
    directoRuta.textContent = textoDirecto(ruta);
}

async function cargarRuta() {
    rutasPedidas += 1;
    const pedida = rutasPedidas;
    try {
        const ruta = await pedir(urlRuta);
        if (pedida === rutasPedidas) {
            pintarRuta(ruta);
        }
    } catch (error) {
        if (pedida === rutasPedidas) {
            seccionRuta.classList.add('d-none');
        }
    }
}

// ---------- Avisos y peticiones ----------

// Cada tipo de aviso va a su zona: role="status" se lee al terminar de hablar, role="alert" interrumpe
function mostrarAviso(texto, tipo) {
    const esError = tipo === 'danger';
    clearTimeout(temporizadorAviso);
    cajaAviso.className = `aviso-caja alert alert-${tipo}`;
    avisoEstado.textContent = esError ? '' : texto;
    avisoError.textContent = esError ? texto : '';
    aviso.classList.add('visible');
    if (!esError) {
        temporizadorAviso = setTimeout(ocultarAviso, DURACION_AVISO_MS);
    }
}

// Al empezar otra acción, para que un error anterior no parezca suyo
function ocultarAviso() {
    clearTimeout(temporizadorAviso);
    aviso.classList.remove('visible');
    avisoEstado.textContent = '';
    avisoError.textContent = '';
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

// Devuelve si se pudo cargar: quien llama decide qué hacer si falla
async function cargarPasaporte() {
    try {
        pintarPasaporte(await pedir(urlPasaporte));
        return true;
    } catch (error) {
        mostrarAviso(error.message, 'danger');
        return false;
    }
}

function mostrarPasaporteNoDisponible() {
    nombreViajero.textContent = 'Pasaporte no disponible';
    navPestanas.classList.add('d-none');
    panelDestino.classList.add('d-none');
    botonImprimirPasaporte.classList.add('d-none');
    botonGuardarPng.classList.add('d-none');
}

function esLaUltimaPedida(planetaId) {
    return planetaId === vistaPreviaPedida;
}

function pintarVistaPrevia(vistaPrevia) {
    vistaPreviaActual = vistaPrevia;
    contenedorVistaPrevia.replaceChildren(crearTarjetaVistaPrevia(vistaPrevia, pasaporteActual));
}

// Al quitar un sello, la vista previa de ese planeta vuelve a ofrecer "Sellar este planeta"
function repintarVistaPrevia() {
    if (vistaPreviaActual !== null) {
        pintarVistaPrevia(vistaPreviaActual);
    }
}

function cerrarVistaPrevia() {
    vistaPreviaPedida = '';
    vistaPreviaActual = null;
    selectorPlaneta.value = '';
    contenedorVistaPrevia.replaceChildren();
}

async function mostrarVistaPrevia(planetaId) {
    ocultarAviso();
    if (planetaId === '') {
        cerrarVistaPrevia();
        return;
    }
    vistaPreviaPedida = planetaId;
    try {
        const vistaPrevia = await pedir(`${urlFichas}/${planetaId}`);
        if (esLaUltimaPedida(planetaId)) {
            mostrarPestana('destino');
            pintarVistaPrevia(vistaPrevia);
            contenedorVistaPrevia.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
    } catch (error) {
        if (esLaUltimaPedida(planetaId)) {
            mostrarAviso(error.message, 'danger');
        }
    }
}

// ---------- Botones ocupados ----------

// Al desactivar un botón el navegador le quita el foco: se recuerda para devolvérselo al terminar
function ocupar(boton) {
    const teniaFoco = document.activeElement === boton;
    boton.disabled = true;
    return teniaFoco;
}

function liberar(boton, teniaFoco) {
    boton.disabled = false;
    if (teniaFoco && boton.isConnected && !boton.closest('[hidden]')) {
        boton.focus({ preventScroll: true });
    }
}

// Para cuando el botón ya no existe (vista previa cerrada, tarjeta repintada)
function enfocarPestana(nombre, teniaFoco) {
    if (teniaFoco) {
        pestanaLlamada(nombre).focus({ preventScroll: true });
    }
}

async function sellar(planetaId, nombrePlaneta, boton) {
    ocultarAviso();
    const teniaFoco = ocupar(boton);
    try {
        const pasaporte = await enviarJson(urlSellos, { planetaId });
        mostrarPestana('pasaporte');
        cerrarVistaPrevia();
        pintarPasaporte(pasaporte);
        enfocarPestana('pasaporte', teniaFoco);
        mostrarAviso(`${nombrePlaneta} sellado en tu pasaporte`, 'success');
        mostrarUltimoSello();
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    } finally {
        liberar(boton, teniaFoco);
    }
}

async function quitarSello(selloId, nombrePlaneta, boton) {
    if (!confirm(`¿Quitar el sello de ${nombrePlaneta}?`)) {
        return;
    }
    ocultarAviso();
    const teniaFoco = ocupar(boton);
    try {
        await pedir(`${urlSellos}/${selloId}`, { method: 'DELETE' });
        if (await cargarPasaporte()) {
            enfocarPestana('pasaporte', teniaFoco);
            mostrarAviso(`Sello de ${nombrePlaneta} quitado`, 'success');
        }
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    } finally {
        liberar(boton, teniaFoco);
    }
}

function verPlaneta(planetaId) {
    selectorPlaneta.value = String(planetaId);
    mostrarVistaPrevia(selectorPlaneta.value);
}

// ---------- Búsqueda en la NASA ----------

function anadirAlSelector(planeta) {
    if (selectorPlaneta.querySelector(`option[value="${planeta.id}"]`)) {
        return;
    }
    const opcion = new Option(planeta.nombre, planeta.id);
    opcion.dataset.nombre = planeta.nombre;
    selectorPlaneta.add(opcion);
    marcarOpcion(opcion);
}

// En la lista de descubiertos el botón es la fila entera: el texto de la acción va en "etiqueta"
function prepararBotonResultado(boton, resultado, etiqueta = boton) {
    if (hayDato(resultado.planetaId)) {
        etiqueta.textContent = 'Ver tarjeta';
        boton.onclick = () => {
            anadirAlSelector({ id: resultado.planetaId, nombre: resultado.nombre });
            verPlaneta(resultado.planetaId);
        };
        return;
    }
    etiqueta.textContent = 'Traer de la NASA';
    boton.onclick = () => traerDeNasa(resultado, boton, etiqueta);
}

function crearResultado(resultado) {
    const elemento = plantillaResultado.content.firstElementChild.cloneNode(true);
    elemento.querySelector('[data-resultado="nombre"]').textContent = resultado.nombre;
    elemento.querySelector('[data-resultado="detalle"]').textContent =
        `Estrella ${resultado.estrella} · descubierto en ${resultado.anioDescubrimiento ?? SIN_DATO}`;
    prepararBotonResultado(elemento.querySelector('[data-resultado="accion"]'), resultado);
    return elemento;
}

function sinTildes(texto) {
    return texto.normalize('NFD').replace(/[̀-ͯ]/g, '');
}

function esDelSistemaSolar(texto) {
    return SISTEMA_SOLAR.has(sinTildes(texto).toLowerCase());
}

function esPluton(texto) {
    return ['pluton', 'pluto'].includes(sinTildes(texto).toLowerCase());
}

function conMayuscula(texto) {
    return texto.charAt(0).toUpperCase() + texto.slice(1);
}

function mostrarMensajeResultados(texto) {
    const mensaje = document.createElement('div');
    mensaje.className = 'list-group-item text-body-secondary';
    mensaje.textContent = texto;
    contenedorResultados.replaceChildren(mensaje);
}

function pintarResultados(resultados) {
    if (resultados.length === 0) {
        mostrarMensajeResultados('La NASA no tiene ningún exoplaneta con ese nombre.');
        return;
    }
    contenedorResultados.replaceChildren(...resultados.map(crearResultado));
}

async function buscarEnNasa(evento) {
    evento.preventDefault();
    const texto = formularioNasa.elements.nombre.value.trim();
    ocultarAviso();
    if (texto.length < MINIMO_BUSQUEDA) {
        mostrarMensajeResultados(`Escribe al menos ${MINIMO_BUSQUEDA} letras.`);
        return;
    }
    if (esPluton(texto)) {
        mostrarMensajeResultados('Plutón es un planeta enano desde 2006, así que no está en el catálogo. '
            + 'Los ocho planetas del sistema solar sí: elígelos en "Elige un planeta de tu catálogo".');
        return;
    }
    if (esDelSistemaSolar(texto)) {
        mostrarMensajeResultados(`${conMayuscula(texto)} es del sistema solar: la NASA no lo tiene en su archivo `
            + 'de exoplanetas, pero ya está en tu catálogo. Elígelo en "Elige un planeta de tu catálogo".');
        return;
    }
    const teniaFoco = ocupar(botonBuscar);
    botonBuscar.textContent = 'Buscando…';
    try {
        pintarResultados(await pedir(`${urlNasa}?nombre=${encodeURIComponent(texto)}`));
    } catch (error) {
        contenedorResultados.replaceChildren();
        mostrarAviso(error.message, 'danger');
    } finally {
        botonBuscar.textContent = 'Buscar';
        liberar(botonBuscar, teniaFoco);
    }
}

// Si el planeta ya está en el catálogo, la API lo devuelve sin volver a pedirlo a la NASA
async function abrirDesdeNasa(nombre) {
    ocultarAviso();
    const planeta = await enviarJson(urlNasa, { nombre });
    anadirAlSelector(planeta);
    verPlaneta(planeta.id);
    return planeta;
}

async function traerDeNasa(resultado, boton, etiqueta) {
    const teniaFoco = ocupar(boton);
    etiqueta.textContent = 'Trayendo…';
    try {
        const planeta = await abrirDesdeNasa(resultado.nombre);
        prepararBotonResultado(boton, { ...resultado, planetaId: planeta.id }, etiqueta);
        mostrarAviso(`${planeta.nombre} añadido a tu catálogo desde la NASA`, 'success');
    } catch (error) {
        prepararBotonResultado(boton, resultado, etiqueta);
        mostrarAviso(error.message, 'danger');
    } finally {
        liberar(boton, teniaFoco);
    }
}

// ---------- Destacados y sorteo ----------

async function abrirDestacado(boton) {
    const subtitulo = boton.querySelector('[data-destacado-subtitulo]');
    const textoOriginal = subtitulo.textContent;
    const teniaFoco = ocupar(boton);
    subtitulo.textContent = 'Trayendo de la NASA…';
    try {
        await abrirDesdeNasa(boton.dataset.destacado);
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    } finally {
        subtitulo.textContent = textoOriginal;
        liberar(boton, teniaFoco);
    }
}

async function sorprender() {
    ocultarAviso();
    const teniaFoco = ocupar(botonAzar);
    textoAzar.textContent = 'Sorteando…';
    try {
        const sorteado = await pedir(urlAzar);
        const planeta = await abrirDesdeNasa(sorteado.nombre);
        mostrarAviso(`Te ha tocado ${planeta.nombre}`, 'info');
    } catch (error) {
        mostrarAviso(error.message, 'danger');
    } finally {
        textoAzar.textContent = 'Sorpréndeme';
        liberar(botonAzar, teniaFoco);
    }
}

// ---------- Descubiertos el año en que naciste ----------

function textoDescubiertos(descubrimientos) {
    const { anio, total, planetas } = descubrimientos;
    if (total === 0 && anio < PRIMER_ANIO_EXOPLANETAS) {
        return `Naciste en ${anio}: todavía no se conocía ningún planeta fuera del sistema solar. `
            + `Los primeros se descubrieron en ${PRIMER_ANIO_EXOPLANETAS}, `
            + `${textoAnios(PRIMER_ANIO_EXOPLANETAS - anio)} después.`;
    }
    if (total === 0) {
        return `En ${anio}, el año en que naciste, no se descubrió ningún exoplaneta.`;
    }
    const descubiertos = total === 1 ? 'se descubrió 1 exoplaneta' : `se descubrieron ${enteros.format(total)} exoplanetas`;
    const masCercanos = planetas.length < total ? ` Estos son los ${planetas.length} más cercanos:` : '';
    return `En ${anio}, el año en que naciste, ${descubiertos}.${masCercanos}`;
}

function ponerEnDescubierto(elemento, campo, texto) {
    elemento.querySelector(`[data-descubierto="${campo}"]`).textContent = texto;
}

// La distancia va antes que la estrella: si la línea no cabe, lo que se corta es la estrella
function datosDescubierto(descubierto) {
    const estrella = `· estrella ${descubierto.estrella}`;
    if (!hayDato(descubierto.distanciaAniosLuz)) {
        return estrella;
    }
    return `· ${formatear(descubierto.distanciaAniosLuz, unDecimal, 'años luz')} ${estrella}`;
}

// La curiosidad la calcula el servidor con los datos de la NASA
function crearDescubierto(descubierto) {
    const fila = plantillaDescubierto.content.firstElementChild.cloneNode(true);
    ponerEnDescubierto(fila, 'nombre', descubierto.nombre);
    ponerEnDescubierto(fila, 'datos', datosDescubierto(descubierto));
    ponerEnDescubierto(fila, 'curiosidad', descubierto.curiosidad ?? '');
    fila.querySelector('[data-descubierto="curiosidad"]').hidden = !hayDato(descubierto.curiosidad);
    prepararBotonResultado(fila, descubierto, fila.querySelector('[data-descubierto="accion"]'));
    return fila;
}

function pintarDescubiertos(descubrimientos) {
    resumenDescubiertos.textContent = textoDescubiertos(descubrimientos);
    listaDescubiertos.replaceChildren(...descubrimientos.planetas.map(crearDescubierto));
}

function prepararDescubiertos() {
    anioDescubiertos.textContent = pasaporteActual.anioNacimiento;
    seccionDescubiertos.classList.remove('d-none');
}

async function cargarDescubiertos() {
    if (!seccionDescubiertos.open || descubiertosCargados) {
        return;
    }
    descubiertosCargados = true;
    resumenDescubiertos.textContent = 'Consultando la NASA…';
    try {
        pintarDescubiertos(await pedir(`${urlDescubiertos}/${pasaporteActual.anioNacimiento}`));
    } catch (error) {
        // Si la NASA falla, se vuelve a intentar al cerrar y abrir la sección
        descubiertosCargados = false;
        resumenDescubiertos.textContent = error.message;
    }
}

// ---------- Imprimir ----------

function imprimirTarjeta(tarjeta) {
    document.body.classList.add('imprimiendo-una');
    tarjeta.classList.add('imprimir');
    window.print();
}

function prepararImpresion() {
    rutaAbiertaAntesDeImprimir = seccionRuta.open;
    seccionRuta.open = true;
}

function terminarImpresion() {
    document.body.classList.remove('imprimiendo-una');
    contenedorSellos.querySelector('.imprimir')?.classList.remove('imprimir');
    seccionRuta.open = rutaAbiertaAntesDeImprimir;
}

// ---------- Guardar como PNG ----------

function prepararCopiaPng() {
    const marco = document.createElement('div');
    marco.className = 'captura-pasaporte d-print-none';
    marco.inert = true;
    marco.setAttribute('aria-hidden', 'true');

    const contenido = document.createElement('div');
    contenido.className = 'pasaporte-png';
    const cabecera = cabeceraPasaporte.cloneNode(true);
    cabecera.classList.add('mb-4');
    contenido.append(cabecera, contenedorSellos.cloneNode(true));

    if (!seccionRuta.classList.contains('d-none')) {
        const ruta = seccionRuta.cloneNode(true);
        ruta.open = true;
        contenido.append(ruta);
    }

    contenido.querySelectorAll('.d-print-none').forEach(elemento => elemento.remove());
    marco.append(contenido);
    document.body.append(marco);
    return marco;
}

function descargarPng(archivo) {
    const url = URL.createObjectURL(archivo);
    const enlace = document.createElement('a');
    enlace.href = url;
    enlace.download = 'pasaporte.png';
    document.body.append(enlace);
    try {
        enlace.click();
    } finally {
        enlace.remove();
        // El navegador necesita tiempo para leer el archivo de la descarga.
        setTimeout(() => URL.revokeObjectURL(url), 1000);
    }
}

async function guardarPasaportePng() {
    guardandoPng = true;
    botonGuardarPng.disabled = true;
    botonGuardarPng.setAttribute('aria-busy', 'true');
    let marco;
    try {
        // Si cambian los sellos mientras llega la ruta, se espera la del último pasaporte.
        let ultimaRuta;
        do {
            ultimaRuta = rutaPendiente;
            await ultimaRuta;
        } while (ultimaRuta !== rutaPendiente);
        if (!pasaporteActual.sellos.length) {
            return;
        }

        marco = prepararCopiaPng();
        const contenido = marco.firstElementChild;
        const { width, height } = contenido.getBoundingClientRect();
        // Los pasaportes largos se reducen para conservar todas las tarjetas en un lienzo.
        const pixelRatio = Math.min(2, 16000 / height, Math.sqrt(16000000 / (width * height)));
        const archivo = await window.htmlToImage.toBlob(contenido, { pixelRatio, skipFonts: true });
        if (!archivo?.size) {
            throw new Error('El PNG está vacío');
        }
        descargarPng(archivo);
    } catch (error) {
        mostrarAviso('No se pudo guardar el pasaporte como PNG. Inténtalo de nuevo.', 'danger');
    } finally {
        marco?.remove();
        guardandoPng = false;
        botonGuardarPng.removeAttribute('aria-busy');
        botonGuardarPng.disabled = pasaporteActual.sellos.length === 0;
    }
}

// ---------- Inicio ----------

// Sin sellos todavía, la página empieza en "Elegir destino"
function elegirPestanaInicial() {
    if (pasaporteActual.sellos.length === 0) {
        mostrarPestana('destino');
    }
}

async function iniciar() {
    if (!await cargarPasaporte()) {
        mostrarPasaporteNoDisponible();
        return;
    }
    elegirPestanaInicial();
    prepararDescubiertos();
}

pestanas.forEach(pestana => pestana.addEventListener('click', () => mostrarPestana(pestana.dataset.pestana)));
navPestanas.addEventListener('keydown', moverEntrePestanas);
botonIrADestino.addEventListener('click', () => mostrarPestana('destino'));
selectorPlaneta.addEventListener('change', () => mostrarVistaPrevia(selectorPlaneta.value));
formularioNasa.addEventListener('submit', buscarEnNasa);
botonAzar.addEventListener('click', sorprender);
botonesDestacados.forEach(boton => boton.addEventListener('click', () => abrirDestacado(boton)));
seccionDescubiertos.addEventListener('toggle', cargarDescubiertos);
botonCerrarAviso.addEventListener('click', ocultarAviso);
botonImprimirPasaporte.addEventListener('click', () => window.print());
botonGuardarPng.addEventListener('click', guardarPasaportePng);
window.addEventListener('beforeprint', prepararImpresion);
window.addEventListener('afterprint', terminarImpresion);
iniciar();
