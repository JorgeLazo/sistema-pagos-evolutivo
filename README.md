# 💳 Sistema de Pagos Evolutivo
Plataforma backend para la gestión de órdenes y procesamiento transaccional de pagos, diseñada bajo una **arquitectura evolutiva**: comenzando como un **Monolito Modular (DDD & Arquitectura Hexagonal)** y escalando progresivamente hacia una arquitectura de **Microservicios orientados a eventos**.

## 🎯 Objetivo Arquitectónico
Evitar la sobre-ingeniería temprana (microservicios distribuidos desde el día 1) manteniendo un **bajo acoplamiento entre dominios** (`pedidos` y `pagos`), permitiendo extraer servicios independientes con mínimo impacto cuando la escala lo requiera.

## 🛠️ Stack Tecnológico
* **Lenguaje:** Java 17 (Records, Streams, Optional, Pattern Matching)
* **Framework:** Spring Boot 3.x (Web, Data JPA, Validation, Security)
* **Base de Datos & Migraciones:** PostgreSQL + Flyway
* **Testing:** JUnit 5, Mockito, Testcontainers
* **Infraestructura:** Docker & Docker Compose

## 🗺️ Roadmap de Evolución
- [x] **Fase 0:** Inicialización de repositorio, estrategia GitFlow y definición arquitectónica.
- [ ] **Fase 1:** Monolito Modular - Dominio `pedidos` y persistencia con Flyway.
- [ ] **Fase 2:** Dominio `pagos`, manejo de idempotencia y pruebas unitarias/integración.
- [ ] **Fase 3:** Desacoplamiento mediante eventos internos y mensajería asíncrona (Kafka/RabbitMQ).
- [ ] **Fase 4:** Extracción a Microservicios, API Gateway, Resiliencia (Resilience4j) y Seguridad JWT.
