package org.app.spacepassport.model;

import jakarta.persistence.*;

@Entity
public class Viajero {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "fechanacimiento", nullable = false)
    private Date fechanacimiento;

    @Column(name = "peso", nullable = false)
    private String peso;


}
