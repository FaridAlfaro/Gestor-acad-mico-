# 🧭 Backend UniHelp – Arquitectura de Microservicios

El backend de **UniHelp** implementa un conjunto de **microservicios académicos** con **Spring Boot**. Sirve como base práctica para aprender **comunicación entre servicios**, **consumo de APIs** con `RestClient` y **exposición unificada** mediante **Spring Cloud Gateway**.

## 🧩 Estructura del repositorio

```bash
unihelp-backend/
├── ms-materias/     # Servicio base: asignaturas, comisiones y horarios
├── ms-horarios/     # Servicio consumidor: planificación sin choques
├── api-gateway/     # Punto de entrada único (ruteo, CORS, filtros)
└── README.md        # (este documento)
```

## 🗺️ Arquitectura y relaciones de uso

```bash
[ Frontend / Cliente ]
          │  HTTP (/api/**)
          ▼
    ┌──────────────────┐        (8085)
    │   API Gateway    │───────────────────────┐
    └──────────────────┘                       │
           │                                   │
  /api/asignaturas/**                          │ /api/horarios/**
           ▼                                   ▼
  ┌──────────────────┐  (8080)        ┌──────────────────┐  (8081)
  │   ms-materias    │◄───────────────│   ms-horarios    │
  └──────────────────┘                └──────────────────┘
           ▲        Rest Client                │
           │           (HTTP)                  │
           └───────────────────────────────────┘
```

- **Relación clave de uso:** `ms-horarios` **consume** a `ms-materias` mediante **`RestClient`** para obtener asignaturas y sus comisiones, y así construir un **pre‑horario sin choques**.
- **API Gateway** (Spring Cloud Gateway) actúa como **fachada**: enruta `/api/asignaturas/**` a `ms-materias` y `/api/horarios/**` a `ms-horarios`, agrega `X-Request-Id`, aplica CORS y un rate limit didáctico.

### Flujo típico (end‑to‑end)

1. El Frontend llama `POST /api/horarios/sugerir` **al Gateway**.
2. El Gateway redirige la petición a **`ms-horarios`**.
3. `ms-horarios` usa **`RestClient`** para solicitar a **`ms-materias`**:

   - `GET /api/asignaturas/{codigo}` (por cada código solicitado), o bien
   - `GET /api/asignaturas`/`/resumen` (para conjuntos más grandes).
4. Con esas respuestas, `ms-horarios` aplica su heurística de **no superposición** y devuelve el plan sugerido al Gateway, que lo entrega al cliente.

## ⚙️ Tecnologías comunes

|             Componente | Tecnología                     |
| ---------------------: | :----------------------------- |
|               Lenguaje | Java 21                        |
|         Framework base | Spring Boot 3.x                |
| Doc & pruebas manuales | SpringDoc OpenAPI (Swagger UI) |
|   Comunicación interna | Spring `RestClient` (HTTP)     |
|                Gateway | Spring Cloud Gateway           |
|                  Build | Maven                          |

## 🟢 ms-materias (servicio base)

- **Rol:** fuente de verdad de **asignaturas**, **comisiones**, **slots/horarios**.
- **Puerto:** 8080 · **Swagger:** `/swagger-ui.html`
- **Endpoints destacados:**

  - `GET /api/asignaturas` (con comisiones)
  - `GET /api/asignaturas/resumen` (sin comisiones)
  - `GET /api/asignaturas/{codigo}`
  - `GET /api/comisiones/{id}`
- **Notas:** dataset en memoria basado en la estructura real de la carrera, fácil de extender a persistencia.

**Doc específica:** ver `ms-materias/README.md`.

## 🟣 ms-horarios (servicio consumidor)

- **Rol:** genera **pre‑horarios sin choques** consumiendo `ms-materias`.
- **Puerto:** 8081 · **Swagger:** `/swagger-ui.html`
- **Integración:** `RestClient` → `ms-materias`.
- **Endpoint principal:**

  - `POST /api/horarios/sugerir`

**Doc específica:** ver `ms-horarios/README.md`.

## 🟡 api-gateway (fachada)

- **Rol:** entrada unificada; aplica **CORS**, `X-Request-Id`, **logging** y **rate limit** básico.
- **Puerto:** 8085
- **Rutas:**

  - `/api/asignaturas/**` → `http://localhost:8080`
  - `/api/horarios/**` → `http://localhost:8081`

**Doc específica:** ver `api-gateway/README.md`.

## 🚀 Cómo levantar el backend

### Modo manual

En tres terminales separadas:

```bash
cd ms-materias  && mvn spring-boot:run
cd ms-horarios  && mvn spring-boot:run
cd api-gateway  && mvn spring-boot:run
```

Probar:

```bash
# A través del gateway
curl http://localhost:8085/api/asignaturas/resumen
curl -X POST http://localhost:8085/api/horarios/sugerir \
  -H "Content-Type: application/json" \
  -d '{"codigos":["ISI-1AMI","ISI-1AGA"],"preferencias":{"turnoPreferido":"M"}}'
```

## 🎯 Conceptos aplicados

- Comprender **contratos** y **consumo** entre microservicios.
- Practicar `RestClient` + manejo de errores HTTP.
- Aplicar **API Gateway** como entrada única (ruteo, CORS, headers).
- Trazabilidad distribuida simple con `X-Request-Id`.
- Ejercitar despliegue local multi-servicio.
