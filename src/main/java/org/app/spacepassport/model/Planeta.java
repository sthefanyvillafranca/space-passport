package org.app.spacepassport.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
public class Planeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, unique = true)
    private String nombre;

    // radios terrestres (NASA: pl_rade)
    @Positive(message = "El radio debe ser mayor que 0")
    private Double radio;

    // masas terrestres (NASA: pl_bmasse)
    @Positive(message = "La masa debe ser mayor que 0")
    private Double masa;

    // días (NASA: pl_orbper)
    @Positive(message = "El periodo orbital debe ser mayor que 0")
    private Double periodoOrbital;

    // proporción respecto a la Tierra, sin unidad: 1.0 = lo que recibe la Tierra (NASA: pl_insol)
    @Positive(message = "La energía recibida debe ser mayor que 0")
    private Double energiaRecibida;

    // NASA: disc_year
    @Positive(message = "El año debe ser mayor que 0")
    private Integer anioDescubrimiento;

    // NASA: discoverymethod, por ejemplo "Transit"
    private String metodo;

    // true si la masa es un mínimo o sale de la relación masa-radio (NASA: pl_bmassprov); null si no se sabe
    private Boolean masaEstimada;

    // true si la NASA calculó el radio en vez de medirlo (NASA: pl_rade_reflink); null si no se sabe
    private Boolean radioEstimado;

    @ManyToOne
    @JoinColumn(name = "estrella_id", nullable = false)
    private Estrella estrella;

    public Planeta() {
    }

    public Planeta(String nombre, Double radio, Double masa, Double periodoOrbital,
                   Double energiaRecibida, Integer anioDescubrimiento, String metodo, Estrella estrella) {
        this.nombre = nombre;
        this.radio = radio;
        this.masa = masa;
        this.periodoOrbital = periodoOrbital;
        this.energiaRecibida = energiaRecibida;
        this.anioDescubrimiento = anioDescubrimiento;
        this.metodo = metodo;
        this.estrella = estrella;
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

    public Double getRadio() {
        return radio;
    }

    public void setRadio(Double radio) {
        this.radio = radio;
    }

    public Double getMasa() {
        return masa;
    }

    public void setMasa(Double masa) {
        this.masa = masa;
    }

    public Double getPeriodoOrbital() {
        return periodoOrbital;
    }

    public void setPeriodoOrbital(Double periodoOrbital) {
        this.periodoOrbital = periodoOrbital;
    }

    public Double getEnergiaRecibida() {
        return energiaRecibida;
    }

    public void setEnergiaRecibida(Double energiaRecibida) {
        this.energiaRecibida = energiaRecibida;
    }

    public Integer getAnioDescubrimiento() {
        return anioDescubrimiento;
    }

    public void setAnioDescubrimiento(Integer anioDescubrimiento) {
        this.anioDescubrimiento = anioDescubrimiento;
    }

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public Boolean getMasaEstimada() {
        return masaEstimada;
    }

    public void setMasaEstimada(Boolean masaEstimada) {
        this.masaEstimada = masaEstimada;
    }

    public Boolean getRadioEstimado() {
        return radioEstimado;
    }

    public void setRadioEstimado(Boolean radioEstimado) {
        this.radioEstimado = radioEstimado;
    }

    public Estrella getEstrella() {
        return estrella;
    }

    public void setEstrella(Estrella estrella) {
        this.estrella = estrella;
    }
}
