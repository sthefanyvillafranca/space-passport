package org.app.spacepassport.model;

import jakarta.persistence.*;

@Entity
public class Sello {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha", nullable = false)
    private Date fecha; // todo importar Date o de java o de sql

    @ManyToOne
    @JoinColumn(name = "idplaneta", nullable = false)
    private Planeta planeta;

    @ManyToOne
    @JoinColumn(name = "idviajero", nullable = false)
    private Viajero viajero;
}
