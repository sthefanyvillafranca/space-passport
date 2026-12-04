package org.app.spacepassport.model;

import jakarta.persistence.*;
import java.time.Period;

@Entity
public class Planeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "radio", nullable = false)
    private Long radio;

    @Column(name = "masa", nullable = false)
    private Long masa;

    // medir en tiempo
    @Column(name = "periodoOrbital", nullable = false)
    private Period periodoOrbital;

    //julios (kilovatios-hora)
    @Column(name = "energiaRecibida", nullable = false)
    private Long energiaRecibida;

    @Column(name = "anioDescubrimiento", nullable = false)
    private int anioDescubrimiento;

    // todo : metodo(?
    @Column(name = "metodo", nullable = false)
    private int metodo;


    @ManyToOne
    @JoinColumn(name = "idestrella", nullable = false)
    private Estrella estrella;

}
