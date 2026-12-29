package com.finalproject.workshop.exception;

import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

public class Paginacion {
    public static Pageable crear(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paginación inválida");
        return PageRequest.of(page, size, Sort.by("id"));
    }
}