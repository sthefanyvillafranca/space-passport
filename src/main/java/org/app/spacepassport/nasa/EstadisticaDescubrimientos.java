package org.app.spacepassport.nasa;

// Una barra del gráfico: cuántos planetas se descubrieron un año.
// La consulta ya llama "anio" a la columna disc_year, así que el mismo nombre sirve para leer la NASA y para responder
public record EstadisticaDescubrimientos(Integer anio, Long total) {
}
