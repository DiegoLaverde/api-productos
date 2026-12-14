package com.aaw.productos.service;

import com.aaw.productos.dto.ProductoRequest;
import com.aaw.productos.dto.ProductoResponse;
import com.aaw.productos.entity.Producto;
import com.aaw.productos.exception.RecursoDuplicadoException;
import com.aaw.productos.exception.RecursoNoEncontradoException;
import com.aaw.productos.mapper.ProductoMapper;
import com.aaw.productos.repository.ProductoRepository;
import com.aaw.productos.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository repository;

    private ProductoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ProductoServiceImpl(repository, new ProductoMapper());
    }

    private static Producto producto(Long id, String nombre) {
        Producto producto = new Producto(nombre, "Descripción de prueba", new BigDecimal("100000.00"));
        ReflectionTestUtils.setField(producto, "id", id);
        return producto;
    }

    @Test
    @DisplayName("crear: guarda y devuelve el producto cuando el nombre está disponible")
    void crearProductoValido() {
        var request = new ProductoRequest("Teclado", "Mecánico", new BigDecimal("150000.00"));
        when(repository.existsByNombreIgnoreCase("Teclado")).thenReturn(false);
        when(repository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 1L);
            return p;
        });

        ProductoResponse respuesta = service.crear(request);

        assertThat(respuesta.id()).isEqualTo(1L);
        assertThat(respuesta.nombre()).isEqualTo("Teclado");
        assertThat(respuesta.precio()).isEqualByComparingTo("150000.00");
    }

    @Test
    @DisplayName("crear: lanza RecursoDuplicadoException si el nombre ya existe")
    void crearProductoDuplicado() {
        var request = new ProductoRequest("Teclado", null, BigDecimal.TEN);
        when(repository.existsByNombreIgnoreCase("Teclado")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(RecursoDuplicadoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerPorId: lanza RecursoNoEncontradoException si el id no existe")
    void obtenerInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("actualizar: modifica los datos de un producto existente")
    void actualizarExistente() {
        Producto existente = producto(1L, "Teclado");
        var request = new ProductoRequest("Teclado inalámbrico", "Bluetooth", new BigDecimal("200000.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Teclado inalámbrico", 1L)).thenReturn(false);
        when(repository.save(existente)).thenReturn(existente);

        ProductoResponse respuesta = service.actualizar(1L, request);

        assertThat(respuesta.nombre()).isEqualTo("Teclado inalámbrico");
        assertThat(respuesta.precio()).isEqualByComparingTo("200000.00");
    }

    @Test
    @DisplayName("eliminar: borra el producto cuando existe")
    void eliminarExistente() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminar(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("eliminar: lanza RecursoNoEncontradoException si el id no existe")
    void eliminarInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.eliminar(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repository, never()).deleteById(anyLong());
    }
}
