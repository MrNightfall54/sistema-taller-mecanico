package com.finalproject.workshop.dto;

public record LoginResponse(
        String token,
        String nombre,
        String rol
) {
}