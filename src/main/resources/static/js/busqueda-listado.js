const campoBusqueda = document.getElementById('busqueda-nombre');
const estadoBusqueda = document.getElementById('estado-busqueda');
const nombresListado = Array.from(document.querySelectorAll('#resultados-busqueda [data-nombre]'), celda => ({
    nombre: celda.textContent.toLowerCase(),
    fila: celda.closest('tr')
}));

function filtrarPorNombre() {
    const consulta = campoBusqueda.value.trim().toLowerCase();
    let hayCoincidencias = false;

    for (const { nombre, fila } of nombresListado) {
        const coincide = nombre.includes(consulta);
        fila.hidden = !coincide;
        hayCoincidencias ||= coincide;
    }

    estadoBusqueda.textContent = nombresListado.length > 0 && !hayCoincidencias ? 'No hay coincidencias.' : '';
}

campoBusqueda.addEventListener('input', filtrarPorNombre);
filtrarPorNombre();
