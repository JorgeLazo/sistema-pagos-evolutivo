# 💳 Sistema de Pagos Evolutivo (Microservicios + Angular + Kubernetes)

Plataforma transaccional Full Stack para la gestión de órdenes y procesamiento de pagos, construida siguiendo una **arquitectura evolutiva**: partiendo desde un **Monolito Modular (DDD táctico)** hasta evolucionar hacia una arquitectura de **Microservicios Event-Driven** con **API Gateway**, **Database per Service**, **Resiliencia**, cliente **Angular** y despliegue en **Kubernetes**.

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
* **Orquestación en Kubernetes (`k8s/`):** Manifiestos declarativos con aislamiento por `Namespace`, externalización de configuración (`ConfigMap` y `Secret`), exposición `LoadBalancer` y sondas de salud (`readinessProbe` y `livenessProbe` sobre `/actuator/health`).

## 🛠️ Stack Tecnológico

* **Backend & Microservicios:** Java 17 (Records, Streams, Optional), Spring Boot 3, Spring Cloud Gateway, Resilience4j, Spring Data JPA, Spring Security (JWT), Validation, Actuator
* **Frontend:** Angular (Standalone Components, Signals, HttpClient Interceptors) + Nginx Alpine
* **Bases de Datos & Migraciones:** PostgreSQL 16 + Flyway
* **Mensajería:** RabbitMQ 3.13 (AMQP + JSON Message Converter)
* **Documentación API:** OpenAPI 3 / Swagger UI (`springdoc`)
* **Testing:** JUnit 5, Mockito, `@WebMvcTest` (`MockMvc`)
* **DevOps, CI & Orquestación:** Docker (Multi-stage builds), Docker Compose, GitHub Actions y Kubernetes

## 📁 Estructura del Repositorio

```text
sistema-pagos-evolutivo/
├── api-gateway/        # Spring Cloud Gateway (:8080) - Enrutamiento y CORS
├── pedidos-service/    # Microservicio de Órdenes, Auth JWT y Consumidor de Eventos (:8081)
├── pagos-service/      # Microservicio Transaccional, Idempotencia y Circuit Breaker (:8082)
├── frontend/           # Aplicación Web Angular (:4200)
├── k8s/                # Manifiestos de Kubernetes (Namespace, ConfigMap, Secrets, Deployments, Services)
├── docker/postgres/    # Script de inicialización multi-base de datos
├── .github/workflows/  # Pipeline CI automatizado con GitHub Actions
└── docker-compose.yml  # Orquestación local de los 6 contenedores
```

## 🚀 Opción 1: Ejecutar con Docker Compose

1. **Levantar toda la arquitectura con un comando:**
   ```bash
   docker compose up -d --build
   ```

2. **Detener los contenedores:**
   ```bash
   docker compose down
   ```

## ☸️ Opción 2: Desplegar en Kubernetes (Docker Desktop / Minikube / Kind)

1. **Aplicar los manifiestos en el clúster:**
   ```bash
   kubectl apply -f k8s/
   ```

2. **Crear la segunda base de datos en el pod de PostgreSQL y verificar el estado:**
   ```bash
   kubectl exec -it deployment/postgres -n sistema-pagos -- psql -U pagos_user -d sistema_pagos -c "CREATE DATABASE pagos_db;"
   kubectl get pods -n sistema-pagos
   ```

3. **Eliminar el entorno del clúster:**
   ```bash
   kubectl delete namespace sistema-pagos
   ```

## 🌐 Accesos y Credenciales de Prueba

* **Frontend Angular:** `http://localhost:4200`
* **API Gateway:** `http://localhost:8080`
* **Swagger UI (`pedidos-service`):** `http://localhost:8081/swagger-ui.html`
* **Swagger UI (`pagos-service`):** `http://localhost:8082/swagger-ui.html`
* **RabbitMQ Management UI:** `http://localhost:15672` (user: `pagos_rabbit` / pass: `pagos_rabbit_pass`)

**Usuarios configurados:**
* **Admin (puede crear pedidos y aprobar pagos):** `jorge` / `Admin123!`
* **Cliente (solo puede crear y consultar pedidos):** `cliente` / `Cliente123!`

## 🧪 Ejecutar las pruebas automatizadas

```bash
cd pedidos-service && ./mvnw test
```
