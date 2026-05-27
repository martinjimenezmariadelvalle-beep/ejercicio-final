package com.ejerciciofinal.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class TematicaNoEncontradaException extends RuntimeException {

    public TematicaNoEncontradaException(Long id) {
        super("Tematica con id " + id + " no encontrada");
    }
}
