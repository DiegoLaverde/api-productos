package com.aaw.productos.exception;

/**
 * Se lanza cuando una operación violaría una regla de unicidad. Se traduce a HTTP 409.
 */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
