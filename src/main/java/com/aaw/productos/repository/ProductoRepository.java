package com.aaw.productos.repository;

import com.aaw.productos.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de productos. Spring Data JPA genera la implementación;
 * las consultas derivadas se construyen a partir del nombre del método, sin SQL manual.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
