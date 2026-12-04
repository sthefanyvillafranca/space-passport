package org.app.spacepassport.model;

import jakarta.persistence.*;

@Entity
public class Estrella {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "tempreatura", nullable = false)
    private Long tempreatura;

    @Column(name = "distancia", nullable = false)
    private Long distancia;

}
