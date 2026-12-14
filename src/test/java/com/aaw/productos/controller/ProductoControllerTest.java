package com.aaw.productos.controller;

import com.aaw.productos.dto.ProductoRequest;
import com.aaw.productos.dto.ProductoResponse;
import com.aaw.productos.exception.RecursoNoEncontradoException;
import com.aaw.productos.service.ProductoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    private static final String URL = "/api/v1/productos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductoService service;

    private final ProductoResponse teclado =
            new ProductoResponse(1L, "Teclado", "Mecánico", new BigDecimal("150000.00"));

    @Test
    @DisplayName("GET /productos → 200 con el listado")
    void listar() throws Exception {
        when(service.listar()).thenReturn(List.of(teclado));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Teclado"));
    }

    @Test
    @DisplayName("GET /productos/{id} inexistente → 404 en formato Problem Details")
    void obtenerInexistente() throws Exception {
        when(service.obtenerPorId(99L)).thenThrow(new RecursoNoEncontradoException("producto", 99L));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("POST /productos válido → 201 con cabecera Location")
    void crearValido() throws Exception {
        var request = new ProductoRequest("Teclado", "Mecánico", new BigDecimal("150000.00"));
        when(service.crear(any(ProductoRequest.class))).thenReturn(teclado);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/productos/1")))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /productos inválido → 400 con el detalle de cada campo")
    void crearInvalido() throws Exception {
        var cuerpo = Map.of("nombre", "", "precio", -5);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuerpo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.precio").exists());
        verify(service, never()).crear(any());
    }

    @Test
    @DisplayName("PUT /productos/{id} → 200 con el producto actualizado")
    void actualizar() throws Exception {
        var request = new ProductoRequest("Teclado", "Mecánico RGB", new BigDecimal("160000.00"));
        var actualizado = new ProductoResponse(1L, "Teclado", "Mecánico RGB", new BigDecimal("160000.00"));
        when(service.actualizar(any(Long.class), any(ProductoRequest.class))).thenReturn(actualizado);

        mockMvc.perform(put(URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Mecánico RGB"));
    }

    @Test
    @DisplayName("DELETE /productos/{id} → 204 sin contenido")
    void eliminar() throws Exception {
        mockMvc.perform(delete(URL + "/1"))
                .andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }
}
