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

    // true si la masa no es un valor medido: sale de la relación masa-radio, es un mínimo o es un límite
    // (NASA: pl_bmassprov y pl_bmasselim); null si no se sabe
    private Boolean masaEstimada;

    // true si la masa real es igual o mayor: "Msini", "Msin(i)/sin(i)" o un límite inferior; null si no se sabe
    private Boolean masaMinima;

    // true si la masa real es igual o menor: un límite superior (NASA: pl_bmasselim = 1); null si no se sabe
    private Boolean masaMaxima;

    // true si el radio no es un valor medido: lo calculó la NASA o es un límite
    // (NASA: pl_rade_reflink y pl_radelim); null si no se sabe
    private Boolean radioEstimado;

    // true si el radio real es igual o mayor: un límite inferior (NASA: pl_radelim = -1); null si no se sabe
    private Boolean radioMinimo;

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

    public Boolean getMasaMinima() {
        return masaMinima;
    }

    public void setMasaMinima(Boolean masaMinima) {
        this.masaMinima = masaMinima;
    }

    public Boolean getMasaMaxima() {
        return masaMaxima;
    }

    public void setMasaMaxima(Boolean masaMaxima) {
        this.masaMaxima = masaMaxima;
    }

    public Boolean getRadioEstimado() {
        return radioEstimado;
    }

    public void setRadioEstimado(Boolean radioEstimado) {
        this.radioEstimado = radioEstimado;
    }

    public Boolean getRadioMinimo() {
        return radioMinimo;
    }

    public void setRadioMinimo(Boolean radioMinimo) {
        this.radioMinimo = radioMinimo;
    }

    public Estrella getEstrella() {
        return estrella;
    }

    public void setEstrella(Estrella estrella) {
        this.estrella = estrella;
    }
}
