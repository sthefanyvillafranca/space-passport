package org.app.spacepassport.nasa;

// Un planeta de la lista "descubiertos el año en que naciste"; planetaId solo tiene valor si ya está en nuestro catálogo
public record Descubierto(String nombre, String estrella, Long planetaId, String curiosidad, Double distanciaAniosLuz,
                          Integer anioDescubrimiento, Double radio, Double masa, Double periodoOrbital,
                          Double energiaRecibida, String metodo, String fechaDescubrimiento) {
}
