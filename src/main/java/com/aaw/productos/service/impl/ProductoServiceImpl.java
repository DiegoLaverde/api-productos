package com.aaw.productos.service.impl;

import com.aaw.productos.dto.ProductoRequest;
import com.aaw.productos.dto.ProductoResponse;
import com.aaw.productos.entity.Producto;
import com.aaw.productos.exception.RecursoDuplicadoException;
import com.aaw.productos.exception.RecursoNoEncontradoException;
import com.aaw.productos.mapper.ProductoMapper;
import com.aaw.productos.repository.ProductoRepository;
import com.aaw.productos.service.ProductoService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación de las reglas de negocio de productos.
 * Lecturas en transacciones de solo lectura; escrituras en transacciones completas.
 */
@Service
@Transactional(readOnly = true)
public class ProductoServiceImpl implements ProductoService {

    private static final String RECURSO = "producto";

    private final ProductoRepository repository;
    private final ProductoMapper mapper;

    public ProductoServiceImpl(ProductoRepository repository, ProductoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<ProductoResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public ProductoResponse obtenerPorId(Long id) {
        return mapper.toResponse(buscarPorId(id));
    }

    @Override
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        validarNombreUnico(request.nombre(), null);
        Producto guardado = repository.save(mapper.toEntity(request));
        return mapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarPorId(id);
        validarNombreUnico(request.nombre(), id);
        mapper.actualizarEntidad(producto, request);
        return mapper.toResponse(repository.save(producto));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNoEncontradoException(RECURSO, id);
        }
        repository.deleteById(id);
    }

    private Producto buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(RECURSO, id));
    }

    /** Regla de negocio: no pueden existir dos productos con el mismo nombre (sin distinguir mayúsculas). */
    private void validarNombreUnico(String nombre, Long idActual) {
        boolean duplicado = (idActual == null)
                ? repository.existsByNombreIgnoreCase(nombre)
                : repository.existsByNombreIgnoreCaseAndIdNot(nombre, idActual);
        if (duplicado) {
            throw new RecursoDuplicadoException("Ya existe un producto con el nombre '%s'".formatted(nombre));
        }
    }
}
