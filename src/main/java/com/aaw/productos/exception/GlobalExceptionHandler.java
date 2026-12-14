package com.aaw.productos.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejo centralizado de errores. Todas las respuestas de error siguen el estándar
 * RFC 9457 (Problem Details): type, title, status, detail, instance + timestamp.
 * Nunca se exponen trazas ni detalles internos al cliente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String TIMESTAMP = "timestamp";

    // ---------- Errores de negocio ----------

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ProblemDetail manejarDuplicado(RecursoDuplicadoException ex, HttpServletRequest request) {
        return construir(HttpStatus.CONFLICT, "Recurso duplicado", ex.getMessage(), request.getRequestURI());
    }

    // ---------- Errores de persistencia ----------

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridad(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Violación de integridad en {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return construir(HttpStatus.CONFLICT, "Conflicto de datos",
                "La operación viola una restricción de integridad de la base de datos", request.getRequestURI());
    }

    // ---------- Errores de entrada (sobrescriben el comportamiento por defecto de Spring) ----------

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problema = construir(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos",
                "La solicitud contiene campos con valores no válidos", ruta(request));
        problema.setProperty("errores", errores);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ProblemDetail problema = construir(HttpStatus.BAD_REQUEST, "Cuerpo de la solicitud inválido",
                "El JSON enviado está mal formado o contiene tipos de datos incorrectos", ruta(request));
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers,
                                                        HttpStatusCode status,
                                                        WebRequest request) {
        ProblemDetail problema = construir(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                "El valor '%s' no tiene el tipo esperado".formatted(ex.getValue()), ruta(request));
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    /** Añade el timestamp a los errores que Spring resuelve por defecto (405, 415, ruta inexistente, etc.). */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        if (body instanceof ProblemDetail problema
                && (problema.getProperties() == null || !problema.getProperties().containsKey(TIMESTAMP))) {
            problema.setProperty(TIMESTAMP, Instant.now());
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    // ---------- Último recurso ----------

    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarGeneral(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor",
                "Ocurrió un error inesperado. Intente nuevamente más tarde.", request.getRequestURI());
    }

    // ---------- Utilidades ----------

    private ProblemDetail construir(HttpStatus status, String titulo, String detalle, String ruta) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalle);
        problema.setTitle(titulo);
        if (ruta != null) {
            problema.setInstance(URI.create(ruta));
        }
        problema.setProperty(TIMESTAMP, Instant.now());
        return problema;
    }

    private String ruta(WebRequest request) {
        return (request instanceof ServletWebRequest servletRequest)
                ? servletRequest.getRequest().getRequestURI()
                : null;
    }
}
