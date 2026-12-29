package com.finalproject.workshop.dto;

public record UsuarioActual(
        Long id,
        String nombre,
        String correo,
        String rol
) {
}