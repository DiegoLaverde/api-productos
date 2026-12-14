# API de Productos — Servicios RESTful CRUD

Backend construido con **Java 21**, **Spring Boot 3.5**, **Spring Data JPA (Hibernate)** y **PostgreSQL** que expone operaciones CRUD sobre la entidad `Producto`.

Actividad sumativa — Unidad 2, módulo *Arquitectura de Aplicaciones Web*.

## Stack

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5 (Web, Validation) |
| ORM | Spring Data JPA + Hibernate |
| Base de datos | PostgreSQL 16 |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit 5, Mockito, AssertJ, MockMvc |
| Build | Maven |

## Arquitectura

El proyecto sigue una **arquitectura en capas** con responsabilidades separadas. Cada capa depende solo de la siguiente, y el controlador depende de la interfaz del servicio, no de su implementación (principio de inversión de dependencias).

```
Cliente HTTP (Postman / Swagger)
        │  JSON
        ▼
┌──────────────────────┐    DTO (records)      ┌─────────────────────┐
│ controller           │ ◄──────────────────── │ exception           │
│ Traduce HTTP ↔ DTO   │   errores → RFC 9457   │ Manejo global       │
└─────────┬────────────┘                        └─────────────────────┘
          ▼
┌──────────────────────┐        ┌──────────┐
│ service (interfaz)   │ ─────► │ mapper   │  DTO ↔ Entidad
│ service.impl         │        └──────────┘
│ Reglas de negocio    │
│ Transacciones        │
└─────────┬────────────┘
          ▼
┌──────────────────────┐
│ repository           │  Spring Data JPA (sin SQL manual)
└─────────┬────────────┘
          ▼
┌──────────────────────┐
│ entity  → PostgreSQL │  Hibernate crea la tabla "productos"
└──────────────────────┘
```

### Estructura de paquetes

```
src/main/java/com/aaw/productos
├── ProductosApplication.java        # Punto de entrada
├── config/OpenApiConfig.java        # Metadatos de Swagger
├── controller/ProductoController    # Endpoints REST
├── dto/ProductoRequest              # Entrada validada (record)
├── dto/ProductoResponse             # Salida (record)
├── entity/Producto                  # Entidad JPA
├── exception/                       # Excepciones de negocio y manejador global
├── mapper/ProductoMapper            # Conversión DTO ↔ entidad
├── repository/ProductoRepository    # Acceso a datos (JpaRepository)
└── service/                         # Interfaz + implementación de la lógica de negocio
```

### Decisiones de diseño

- **DTO separados de la entidad.** La API nunca expone la entidad JPA. El cliente no puede enviar el `id` ni manipular campos internos.
- **Validación declarativa** con Bean Validation en el DTO: nombre obligatorio (máx. 100), descripción opcional (máx. 255), precio obligatorio, no negativo, máximo 2 decimales.
- **`BigDecimal` para el precio**, evitando errores de redondeo de `double` en valores monetarios.
- **Regla de negocio:** el nombre del producto es único sin distinguir mayúsculas (respuesta 409).
- **Manejo de errores centralizado** con `@RestControllerAdvice` y formato estándar **RFC 9457 (Problem Details)**. No se exponen trazas al cliente; los errores inesperados se registran en el log.
- **Transacciones:** lecturas con `readOnly = true`, escrituras transaccionales.
- **Inyección por constructor**, sin `@Autowired` en atributos, lo que facilita las pruebas unitarias.
- **Credenciales fuera del código:** se leen de variables de entorno o de un archivo `.env` ignorado por Git.
- **Versionado de la API** en la ruta (`/api/v1`).

## Modelo

| Atributo | Tipo | Restricciones |
|---|---|---|
| `id` | Long | Generado por la base de datos (IDENTITY) |
| `nombre` | String | Obligatorio, único, máx. 100 |
| `descripcion` | String | Opcional, máx. 255 |
| `precio` | BigDecimal(12,2) | Obligatorio, ≥ 0 |

La tabla la crea Hibernate automáticamente (`spring.jpa.hibernate.ddl-auto=update`). El proyecto no contiene ninguna sentencia SQL escrita a mano.

## Endpoints

Base: `http://localhost:8080/api/v1`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/productos` | Lista todos los productos | 200 |
| GET | `/productos/{id}` | Obtiene un producto | 200, 404 |
| POST | `/productos` | Crea un producto | 201 + `Location`, 400, 409 |
| PUT | `/productos/{id}` | Actualiza un producto | 200, 400, 404, 409 |
| DELETE | `/productos/{id}` | Elimina un producto | 204, 404 |

Ejemplo de cuerpo para POST/PUT:

```json
{
  "nombre": "Teclado mecánico",
  "descripcion": "Teclado RGB con switches rojos",
  "precio": 189900.00
}
```

Ejemplo de error de validación (400):

```json
{
  "type": "about:blank",
  "title": "Datos de entrada inválidos",
  "status": 400,
  "detail": "La solicitud contiene campos con valores no válidos",
  "instance": "/api/v1/productos",
  "timestamp": "2026-12-09T15:30:00Z",
  "errores": {
    "nombre": "El nombre es obligatorio",
    "precio": "El precio no puede ser negativo"
  }
}
```

## Ejecución

### Requisitos
- JDK 21
- Maven 3.9+ (o el soporte Maven de IntelliJ / VS Code)
- Docker (para la base de datos local) o una instancia de PostgreSQL

### Pasos

```bash
# 1. Configurar variables (opcional si usa los valores por defecto)
cp .env.example .env

# 2. Levantar PostgreSQL
docker compose up -d

# 3. Ejecutar pruebas y arrancar la aplicación
mvn clean verify
mvn spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificación OpenAPI: http://localhost:8080/v3/api-docs

### Base de datos en la nube
Basta con cambiar `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en el `.env` por los datos del proveedor (Supabase, Render, Azure). No se requiere ningún cambio de código.

## Pruebas

**Automatizadas** (`mvn test`): pruebas unitarias del servicio con Mockito y pruebas de la capa web con `@WebMvcTest` (códigos HTTP, validación, formato de errores, cabecera `Location`).

**Manuales:** importe `postman/API-Productos.postman_collection.json` en Postman y ejecútela con el *Collection Runner*. Prueba GET, POST, PUT y DELETE, además de los casos de error 400, 404 y 409. El id creado se guarda automáticamente en la variable `productoId`.
