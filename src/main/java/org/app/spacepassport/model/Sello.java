package org.app.spacepassport.model;

import jakarta.persistence.*;

import java.time.LocalDate;

// Un planeta se sella una sola vez por pasaporte, también si llegan dos peticiones a la vez
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"viajero_id", "planeta_id"}))
public class Sello {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @ManyToOne
    @JoinColumn(name = "viajero_id", nullable = false)
    private Viajero viajero;

    @ManyToOne
    @JoinColumn(name = "planeta_id", nullable = false)
    private Planeta planeta;

    public Sello() {
    }

    public Sello(LocalDate fecha, Viajero viajero, Planeta planeta) {
        this.fecha = fecha;
        this.viajero = viajero;
        this.planeta = planeta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Viajero getViajero() {
        return viajero;
    }

    public void setViajero(Viajero viajero) {
        this.viajero = viajero;
    }

    public Planeta getPlaneta() {
        return planeta;
    }

    public void setPlaneta(Planeta planeta) {
        this.planeta = planeta;
    }
}
