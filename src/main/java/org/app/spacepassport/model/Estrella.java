package org.app.spacepassport.model;

import jakarta.persistence.*;

@Entity
public class Estrella {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    // kelvin (NASA: st_teff)
    private Double temperatura;

    // pársecs desde la Tierra (NASA: sy_dist)
    private Double distancia;

    public Estrella() {
    }

    public Estrella(String nombre, Double temperatura, Double distancia) {
        this.nombre = nombre;
        this.temperatura = temperatura;
        this.distancia = distancia;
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
}
