package com.aaw.productos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadatos de la documentación OpenAPI expuesta en /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiProductos() {
        return new OpenAPI().info(new Info()
                .title("API de Productos")
                .version("v1")
                .description("Servicios RESTful CRUD sobre la entidad Producto, "
                        + "construidos con Spring Boot, Spring Data JPA (Hibernate) y PostgreSQL."));
    }
}
