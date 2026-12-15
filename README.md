# 💳 Sistema de Pagos Evolutivo (Microservicios + Angular)

Plataforma transaccional Full Stack para la gestión de órdenes y procesamiento de pagos, construida siguiendo una **arquitectura evolutiva**: partiendo desde un **Monolito Modular (DDD táctico)** hasta evolucionar hacia una arquitectura de **Microservicios Event-Driven** con **API Gateway**, **Database per Service**, **Resiliencia** y cliente **Angular**.

## 🏗️ Arquitectura Distribuida

```text
[ Angular SPA (:4200) ]
          │  (JWT + Idempotency-Key)
          ▼
[ API Gateway (:8080) ] ──(CORS & Routing)──┐
          │                                 │
          ▼                                 ▼
[ pedidos-service (:8081) ] ◄──(RestClient + Circuit Breaker)── [ pagos-service (:8082) ]
          │                                                               │
          ▼                                                               ▼
  (DB: sistema_pagos)                                              (DB: pagos_db)
          ▲                                                               │
          └──────────( RabbitMQ: pago.aprobado - Asíncrono )──────────────┘
```

## 🎯 Decisiones Arquitectónicas y Patrones Aplicados

* **Evolución incremental (Strangler Fig & DDD táctico):** El dominio `pagos` nació desacoplado mediante interfaces de dominio, permitiendo extraerlo a un microservicio independiente (`pagos-service`) sin reescribir su lógica de negocio.
* **API Gateway (`Spring Cloud Gateway`):** Punto único de entrada (`:8080`) que enruta peticiones hacia `pedidos-service` (`:8081`) y `pagos-service` (`:8082`) y centraliza la política `CORS`.
* **Database per Service:** Cada microservicio es dueño exclusivo de su esquema en PostgreSQL (`sistema_pagos` y `pagos_db`), versionados independientemente con **Flyway** y `ddl-auto: validate`.
* **Resiliencia y Tolerancia a Fallos (`Resilience4j`):** La comunicación síncrona (`RestClient`) entre `pagos-service` y `pedidos-service` está protegida mediante **Circuit Breaker** con métodos *fallback* controlados.
* **Control de Idempotencia Bancaria:** El endpoint `POST /api/v1/pagos` exige la cabecera `Idempotency-Key` respaldada por una restricción `UNIQUE` en PostgreSQL, evitando dobles cobros ante reintentos de red o concurrencia.
* **Mensajería Asíncrona (`RabbitMQ`):** Tras confirmar el pago (`AFTER_COMMIT`), `pagos-service` publica eventos JSON en un `TopicExchange` (`pagos.exchange`) consumidos asíncronamente para notificaciones.
* **Seguridad Stateless con JWT y Propagación de Token:** Autenticación con `Spring Security` + `JJWT`, contraseñas cifradas con `BCrypt`, control por roles (`USER`, `ADMIN`) y propagación del token `Bearer` entre microservicios.
* **Frontend Angular Moderno:** Cliente construido con *Standalone Components*, *Signals* e interceptor funcional (`HttpInterceptorFn`) que inyecta el token JWT y genera llaves de idempotencia (`crypto.randomUUID()`).

## 🛠️ Stack Tecnológico

* **Backend & Microservicios:** Java 17 (Records, Streams, Optional), Spring Boot 3, Spring Cloud Gateway, Resilience4j, Spring Data JPA, Spring Security (JWT), Validation, Actuator
* **Frontend:** Angular (Standalone Components, Signals, HttpClient Interceptors) + Nginx Alpine
* **Bases de Datos & Migraciones:** PostgreSQL 16 + Flyway
* **Mensajería:** RabbitMQ 3.13 (AMQP + JSON Message Converter)
* **Documentación API:** OpenAPI 3 / Swagger UI (`springdoc`)
* **Testing:** JUnit 5, Mockito, `@WebMvcTest` (`MockMvc`)
* **DevOps & CI:** Docker (Multi-stage builds), Docker Compose y GitHub Actions

## 📁 Estructura del Repositorio

```text
sistema-pagos-evolutivo/
├── api-gateway/        # Spring Cloud Gateway (:8080) - Enrutamiento y CORS
├── pedidos-service/    # Microservicio de Órdenes, Auth JWT y Consumidor de Eventos (:8081)
├── pagos-service/      # Microservicio Transaccional, Idempotencia y Circuit Breaker (:8082)
├── frontend/           # Aplicación Web Angular (:4200)
├── docker/postgres/    # Script de inicialización multi-base de datos
├── .github/workflows/  # Pipeline CI automatizado con GitHub Actions
└── docker-compose.yml  # Orquestación completa de los 6 contenedores
```

## 🚀 Cómo ejecutar toda la plataforma (Un solo comando)

1. **Levantar la arquitectura completa con Docker Compose:**
   ```bash
   docker compose up -d --build
   ```

2. **Acceder a las aplicaciones y consolas:**
   * **Frontend Angular:** `http://localhost:4200`
   * **API Gateway:** `http://localhost:8080`
   * **Swagger UI (`pedidos-service`):** `http://localhost:8081/swagger-ui.html`
   * **Swagger UI (`pagos-service`):** `http://localhost:8082/swagger-ui.html`
   * **RabbitMQ Management UI:** `http://localhost:15672` (user: `pagos_rabbit` / pass: `pagos_rabbit_pass`)

3. **Credenciales de prueba para la aplicación:**
   * **Admin (puede crear pedidos y aprobar pagos):** `jorge` / `Admin123!`
   * **Cliente (solo puede crear y consultar pedidos):** `cliente` / `Cliente123!`

4. **Detener los contenedores:**
   ```bash
   docker compose down
   ```

## 🧪 Ejecutar las pruebas automatizadas

```bash
# Ejecutar suite de tests unitarios y capa web en pedidos-service
cd pedidos-service && ./mvnw test
```
