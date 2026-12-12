package org.app.spacepassport.glosario;

// Un término de la tarjeta. id sirve de ancla en la página (/glosario#zona-habitable)
public record EntradaGlosario(String id, String termino, String definicion, String fuente) {
}
