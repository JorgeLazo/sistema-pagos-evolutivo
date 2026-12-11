# 💳 Sistema de Pagos Evolutivo

Plataforma backend para la gestión de órdenes y procesamiento transaccional de pagos, diseñada bajo una **arquitectura evolutiva**: comenzando como un **Monolito Modular (DDD táctico)** con estricto aislamiento de dominios, preparado para escalar hacia **Microservicios Event-Driven**.

## 🎯 Decisiones Arquitectónicas Clave
* **Monolito Modular desacoplado:** Los dominios `pedidos` y `pagos` no comparten entidades JPA ni repositorios. Toda comunicación ocurre mediante el contrato público `PedidosApi`, facilitando la futura extracción de `pagos` a un microservicio independiente.
* **Control de Idempotencia Bancaria:** El endpoint `POST /api/v1/pagos` exige la cabecera `Idempotency-Key` respaldada por una restricción `UNIQUE` en PostgreSQL, evitando dobles cobros ante reintentos de red o concurrencia.
* **Seguridad Stateless con JWT y Roles:** Autenticación sin estado mediante `Spring Security` + `JJWT`, contraseñas cifradas con `BCrypt`, control de acceso basado en roles (`USER`, `ADMIN`) y configuración `CORS`.
* **Manejo Global de Errores (RFC 9457):** Uso de `@RestControllerAdvice` y `ProblemDetail` para respuestas HTTP semánticas (`400`, `404`, `409`).
* **Base de Datos Auditada:** Migraciones versionadas con `Flyway` (`V1`, `V2`) y validación estricta de esquema (`ddl-auto: validate`).

## 🛠️ Stack Tecnológico
* **Backend:** Java 17 (Records, Streams, Optional), Spring Boot 3 (Web, Data JPA, Security, Validation, Actuator)
* **Base de Datos:** PostgreSQL 16 + Flyway
* **Documentación API:** OpenAPI 3 / Swagger UI (`springdoc`)
* **Testing:** JUnit 5, Mockito, `@WebMvcTest` (`MockMvc`)
* **DevOps & CI:** Docker (Multi-stage build), Docker Compose y GitHub Actions

## 🗄️ Modelo de Datos
```text
+--------------------------+          +----------------------------------+

|         pedidos          |          |              pagos               |
+--------------------------+          +----------------------------------+

| PK id (BIGSERIAL)        |<---+     | PK id (BIGSERIAL)                |
|    cliente_id (BIGINT)   |    +-----| FK pedido_id (BIGINT)            |
|    monto (NUMERIC 15,2)  |          | UQ idempotency_key (VARCHAR 100) |
|    moneda (VARCHAR 3)    |          |    monto (NUMERIC 15,2)          |
|    estado (VARCHAR 20)   |          |    moneda (VARCHAR 3)            |
|    creado_en (TIMESTAMPTZ|          |    estado (VARCHAR 20)           |
+--------------------------+          |    creado_en (TIMESTAMPTZ)       |
                                      +----------------------------------+
```

## 🚀 Cómo ejecutar el proyecto localmente

1. **Levantar PostgreSQL con Docker Compose:**
   ```bash
   docker compose up -d
   ```

2. **Ejecutar la aplicación Spring Boot:**
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Probar en Swagger UI:**
   * Abre `http://localhost:8080/swagger-ui.html`
   * Autentícate en `POST /api/v1/auth/login` con:
     * **Admin (puede crear pedidos y aprobar pagos):** `jorge` / `Admin123!`
     * **Cliente (solo puede crear/consultar pedidos):** `cliente` / `Cliente123!`
   * Copia el token recibido y pégalo en el botón **Authorize** de Swagger.

## 🧪 Ejecutar la suite de pruebas
```bash
./mvnw test
```
