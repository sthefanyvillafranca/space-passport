package org.app.spacepassport.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
public class Estrella {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, unique = true)
    private String nombre;

    // kelvin (NASA: st_teff)
    @Positive(message = "La temperatura debe ser mayor que 0")
    private Double temperatura;

    // pársecs desde la Tierra (NASA: sy_dist)
    @Positive(message = "La distancia debe ser mayor que 0")
    private Double distancia;

    // grados, de 0 a 360: la "longitud" de la estrella en el cielo (NASA: ra)
    @DecimalMin(value = "0", message = "La ascensión recta va de 0 a 360 grados")
    @DecimalMax(value = "360", message = "La ascensión recta va de 0 a 360 grados")
    private Double ascensionRecta;

    // grados, de -90 a 90: la "latitud" de la estrella en el cielo (NASA: dec)
    @DecimalMin(value = "-90", message = "La declinación va de -90 a 90 grados")
    @DecimalMax(value = "90", message = "La declinación va de -90 a 90 grados")
    private Double declinacion;

    public Estrella() {
    }

    public Estrella(String nombre, Double temperatura, Double distancia) {
        this.nombre = nombre;
        this.temperatura = temperatura;
        this.distancia = distancia;
    }

    public Estrella(String nombre, Double temperatura, Double distancia, Double ascensionRecta, Double declinacion) {
        this(nombre, temperatura, distancia);
        this.ascensionRecta = ascensionRecta;
        this.declinacion = declinacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(Double temperatura) {
        this.temperatura = temperatura;
    }

    public Double getDistancia() {
        return distancia;
    }

    public void setDistancia(Double distancia) {
        this.distancia = distancia;
    }

    public Double getAscensionRecta() {
        return ascensionRecta;
    }

    public void setAscensionRecta(Double ascensionRecta) {
        this.ascensionRecta = ascensionRecta;
    }

    public Double getDeclinacion() {
        return declinacion;
    }

    public void setDeclinacion(Double declinacion) {
        this.declinacion = declinacion;
    }
}
