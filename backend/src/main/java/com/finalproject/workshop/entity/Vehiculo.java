package com.finalproject.workshop.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehiculo")
public class Vehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente value) {
        this.cliente = value;
    }

    @Column(nullable = false, length = 10, unique = true)
    private String placa;

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String value) {
        this.placa = value;
    }

    @Column(nullable = false, length = 40)
    private String marca;

    public String getMarca() {
        return marca;
    }

    public void setMarca(String value) {
        this.marca = value;
    }

    @Column(nullable = false, length = 40)
    private String modelo;

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String value) {
        this.modelo = value;
    }

    @Column(nullable = true, columnDefinition = "SMALLINT")
    private Integer anio;

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer value) {
        this.anio = value;
    }

    @Column(nullable = true, length = 30)
    private String color;

    public String getColor() {
        return color;
    }

    public void setColor(String value) {
        this.color = value;
    }

    @Column(nullable = true, length = 20)
    private String combustible;

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String value) {
        this.combustible = value;
    }
}
