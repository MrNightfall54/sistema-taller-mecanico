package com.finalproject.workshop.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "repuesto")
public class Repuesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @Column(nullable = false, length = 20, unique = true)
    private String codigo;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String value) {
        this.codigo = value;
    }

    @Column(nullable = false, length = 120)
    private String nombre;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String value) {
        this.nombre = value;
    }

    @Column(nullable = true, length = 50)
    private String categoria;

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String value) {
        this.categoria = value;
    }

    @Column(nullable = false)
    private Integer stock;

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer value) {
        this.stock = value;
    }

    @Column(nullable = false)
    private Integer stockMinimo;

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer value) {
        this.stockMinimo = value;
    }

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVenta;

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal value) {
        this.precioVenta = value;
    }

    @Column(nullable = false)
    private Boolean activo = true;

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean value) {
        this.activo = value;
    }
}
