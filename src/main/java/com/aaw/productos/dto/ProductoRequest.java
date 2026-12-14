package com.aaw.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos de entrada para crear o actualizar un producto.
 * El cliente nunca envía el id: lo genera la base de datos.
 */
@Schema(description = "Datos para crear o actualizar un producto")
public record ProductoRequest(

        @Schema(description = "Nombre único del producto", example = "Teclado mecánico")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @Schema(description = "Descripción breve del producto", example = "Teclado RGB con switches rojos")
        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        String descripcion,

        @Schema(description = "Precio del producto", example = "189900.00")
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "El precio admite máximo 10 enteros y 2 decimales")
        BigDecimal precio
) {
    /** Normaliza la entrada antes de validarla: quita espacios y convierte descripciones vacías en null. */
    public ProductoRequest {
        nombre = nombre == null ? null : nombre.strip();
        descripcion = (descripcion == null || descripcion.isBlank()) ? null : descripcion.strip();
    }
}
