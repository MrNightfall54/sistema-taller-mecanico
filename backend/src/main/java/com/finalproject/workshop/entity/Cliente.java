package com.finalproject.workshop.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "cliente")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @Column(nullable = false, length = 10)
    private String tipoDocumento;

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String value) {
        this.tipoDocumento = value;
    }

    @Column(nullable = false, length = 15, unique = true)
    private String numeroDocumento;

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String value) {
        this.numeroDocumento = value;
    }

    @Column(nullable = false, length = 120)
    private String nombres;

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String value) {
        this.nombres = value;
    }

    @Column(nullable = true, length = 15)
    private String telefono;

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String value) {
        this.telefono = value;
    }

    @Column(nullable = true, length = 120)
    private String correo;

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String value) {
        this.correo = value;
    }

    @Column(nullable = true, length = 200)
    private String direccion;

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String value) {
        this.direccion = value;
    }

    @Column(nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime value) {
        this.creadoEn = value;
    }
}