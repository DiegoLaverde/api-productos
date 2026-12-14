package com.aaw.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Representación de un producto devuelta al cliente.
 * Desacopla el contrato de la API de la entidad JPA.
 */
@Schema(description = "Producto registrado")
public record ProductoResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Teclado mecánico") String nombre,
        @Schema(example = "Teclado RGB con switches rojos") String descripcion,
        @Schema(example = "189900.00") BigDecimal precio
) {
}
