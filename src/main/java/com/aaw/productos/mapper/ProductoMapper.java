package com.aaw.productos.mapper;

import com.aaw.productos.dto.ProductoRequest;
import com.aaw.productos.dto.ProductoResponse;
import com.aaw.productos.entity.Producto;
import org.springframework.stereotype.Component;

/**
 * Traduce entre los DTO de la API y la entidad de persistencia.
 */
@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequest request) {
        return new Producto(request.nombre(), request.descripcion(), request.precio());
    }

    public ProductoResponse toResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio());
    }

    public void actualizarEntidad(Producto producto, ProductoRequest request) {
        producto.actualizar(request.nombre(), request.descripcion(), request.precio());
    }
}
