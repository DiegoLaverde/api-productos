package com.aaw.productos.service;

import com.aaw.productos.dto.ProductoRequest;
import com.aaw.productos.dto.ProductoResponse;

import java.util.List;

/**
 * Contrato de la lógica de negocio de productos.
 * El controlador depende de esta abstracción, no de la implementación.
 */
public interface ProductoService {

    List<ProductoResponse> listar();

    ProductoResponse obtenerPorId(Long id);

    ProductoResponse crear(ProductoRequest request);

    ProductoResponse actualizar(Long id, ProductoRequest request);

    void eliminar(Long id);
}
