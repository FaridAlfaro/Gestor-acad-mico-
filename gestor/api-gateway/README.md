# 🔗 Ecosistema UniHelp

> ## Documentación de Microservicios - 🟡 api-gateway

### 🔍 Propósito

Punto de entrada unificado para los servicios de UniHelp. Centraliza peticiones, aplica CORS, logging y rate limiting.

### ⚙️ Tecnologías

* Java 21
* Spring Boot 3.4.4
* Spring Cloud Gateway 2024.0.3
* Reactor Netty
* Lombok

### 🛠️ Estructura

```bash
src/main/java/edu/unihelp/gateway/
├── filter/
│   ├── RequestIdFilter.java
│   ├── LoggingFilter.java
│   └── InMemoryRateLimitFilter.java
└── config/ (application.yml)
```

### 🚀 Ejecución

```bash
mvn spring-boot:run
```

Puerto: **8085**

Rutas activas:

* `/api/asignaturas/**` ➔ ms-materias
* `/api/horarios/**` ➔ ms-horarios

### 💡 Configuración YAML

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: materias
          uri: http://localhost:8080
          predicates:
            - Path=/api/asignaturas/**
        - id: horarios
          uri: http://localhost:8081
          predicates:
            - Path=/api/horarios/**
```

### 🔗 Integraciones

* Reúne todos los servicios bajo un mismo dominio.
* Simplifica la conexión con el frontend.

### 💡 Notas

* Ejemplo práctico de **Spring Cloud Gateway**.
* Muestra implementación de:

  * Filtros globales (logging, headers)
  * Rate limiting básico
  * CORS
  * Propagación de `X-Request-Id`
* Extensible con autenticación Keycloak u OAuth2.
