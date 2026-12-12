package org.app.spacepassport.ficha;

// Por qué un planeta podría ser habitable o no (Espacio.motivoHabitable). En el JSON sale el nombre, por ejemplo
// "DEMASIADA_ENERGIA": la página, la API y el MCP lo explican cada uno a su manera, pero la regla está solo en Espacio
public enum MotivoHabitable {

    // en la zona habitable de su estrella y de tamaño rocoso
    PODRIA_SERLO(true),
    // recibe más energía que el borde interior: el efecto invernadero se desbocaría y el agua se evaporaría
    DEMASIADA_ENERGIA(false),
    // recibe menos energía que el borde exterior: ni con mucho CO2 se evitaría que se congelase
    DEMASIADO_POCA_ENERGIA(false),
    // en la zona, pero mide 1,6 radios terrestres o más: probablemente no es rocoso (Rogers 2015)
    DEMASIADO_GRANDE(false),
    // a la NASA le falta el dato que decide
    SIN_ENERGIA(null),
    SIN_TEMPERATURA_DE_LA_ESTRELLA(null),
    SIN_RADIO(null);

    // true, false o null: lo mismo que el habitable de siempre
    private final Boolean habitable;

    MotivoHabitable(Boolean habitable) {
        this.habitable = habitable;
    }

    public Boolean habitable() {
        return habitable;
    }
}
