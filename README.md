# 💳 Sistema de Pagos Evolutivo (Full Stack)

Plataforma transaccional para la gestión de órdenes y procesamiento de pagos, diseñada bajo una **arquitectura evolutiva**: comenzando como un **Monolito Modular (DDD táctico)** con estricto aislamiento de dominios y cliente **Angular**, preparada para escalar hacia **Microservicios Event-Driven**.

## 🎯 Decisiones Arquitectónicas Clave
* **Monolito Modular desacoplado:** Los dominios `pedidos` y `pagos` no comparten entidades JPA ni repositorios. Toda comunicación ocurre mediante el contrato público `PedidosApi`, facilitando la futura extracción de `pagos` a un microservicio independiente.
* **Control de Idempotencia Bancaria:** El endpoint `POST /api/v1/pagos` exige la cabecera `Idempotency-Key` respaldada por una restricción `UNIQUE` en PostgreSQL, evitando dobles cobros ante reintentos de red o concurrencia.
* **Seguridad Stateless con JWT y Roles:** Autenticación sin estado mediante `Spring Security` + `JJWT`, contraseñas cifradas con `BCrypt`, autorización por roles (`USER`, `ADMIN`) y configuración `CORS`.
* **Frontend Angular Moderno:** Cliente construido con *Standalone Components*, *Signals* e interceptor funcional (`HttpInterceptorFn`) que inyecta el token JWT y genera llaves de idempotencia (`crypto.randomUUID()`).
* **Manejo Global de Errores (RFC 9457):** Uso de `@RestControllerAdvice` y `ProblemDetail` para respuestas HTTP semánticas (`400`, `404`, `409`).
* **Base de Datos Auditada:** Migraciones versionadas con `Flyway` (`V1`, `V2`) y validación estricta de esquema (`ddl-auto: validate`).

## 🛠️ Stack Tecnológico
* **Backend:** Java 17 (Records, Streams, Optional), Spring Boot 3 (Web, Data JPA, Security, Validation, Actuator)
* **Frontend:** Angular (Standalone Components, Signals, HttpClient Interceptors) + Nginx Alpine
* **Base de Datos:** PostgreSQL 16 + Flyway
* **Documentación API:** OpenAPI 3 / Swagger UI (`springdoc`)
* **Testing:** JUnit 5, Mockito, `@WebMvcTest` (`MockMvc`)
* **DevOps & CI:** Docker (Multi-stage builds), Docker Compose y GitHub Actions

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

## 🚀 Cómo ejecutar toda la plataforma (Un solo comando)

1. **Levantar PostgreSQL, Backend y Frontend con Docker Compose:**
   ```bash
   docker compose up -d --build
   ```

2. **Acceder a las aplicaciones:**
   * **Frontend Angular:** `http://localhost:4200`
   * **Swagger UI (API REST):** `http://localhost:8080/swagger-ui.html`
   * **Health Check:** `http://localhost:8080/actuator/health`

3. **Credenciales de prueba:**
   * **Admin (puede crear pedidos y aprobar pagos):** `jorge` / `Admin123!`
   * **Cliente (solo puede crear/consultar pedidos):** `cliente` / `Cliente123!`

4. **Detener los contenedores:**
   ```bash
   docker compose down
   ```

## 🧪 Ejecutar la suite de pruebas del Backend
```bash
./mvnw test
```
