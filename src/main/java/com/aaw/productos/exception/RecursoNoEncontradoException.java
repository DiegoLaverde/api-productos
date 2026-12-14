package com.aaw.productos.exception;

/**
 * Se lanza cuando el recurso solicitado no existe. Se traduce a HTTP 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super("No se encontró el %s con id %d".formatted(recurso, id));
    }
}
