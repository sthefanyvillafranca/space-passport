const campoBusqueda = document.getElementById('busqueda-nombre');
const estadoBusqueda = document.getElementById('estado-busqueda');
const nombresListado = Array.from(document.querySelectorAll('#resultados-busqueda [data-nombre]'), celda => ({
    nombre: paraComparar(celda.textContent),
    fila: celda.closest('tr')
}));

// Sin tildes y en minúsculas, para que "jupiter" encuentre "Júpiter": NFD separa la "ú" en "u" + tilde,
// y la tilde (un signo diacrítico, del U+0300 al U+036F) se quita
function paraComparar(texto) {
    return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase();
}

function filtrarPorNombre() {
    const consulta = paraComparar(campoBusqueda.value.trim());
    let hayCoincidencias = false;
    let coincide;

    for (const { nombre, fila } of nombresListado) {
        coincide = nombre.includes(consulta);
        fila.hidden = !coincide;
        hayCoincidencias ||= coincide;
    }

    estadoBusqueda.textContent = nombresListado.length > 0 && !hayCoincidencias ? 'No hay coincidencias.' : '';
}

campoBusqueda.addEventListener('input', filtrarPorNombre);
filtrarPorNombre();
