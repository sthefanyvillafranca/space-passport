package org.app.spacepassport.nasa;

// Un planeta encontrado en la NASA; planetaId solo tiene valor si ya está en nuestro catálogo
public record ResultadoNasa(String nombre, String estrella, Integer anioDescubrimiento, Long planetaId) {
}
