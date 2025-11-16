# 🔗 Ecosistema UniHelp

> ## Documentación de Microservicios - 🟢 ms-materias

### 🔍 Propósito

Fuente de información académica. Gestiona **asignaturas**, **comisiones** y **horarios** del plan de Ingeniería en Sistemas. Es el microservicio base sobre el que se apoya el resto del backend.

### ⚙️ Tecnologías

* Java 21
* Spring Boot 3.5.0
* Spring Web + Validation
* SpringDoc OpenAPI (Swagger)
* Lombok

### 🛠️ Estructura

```bash
src/main/java/edu/unihelp/materias/
├── api/           # Controladores REST
├── model/         # Entidades: Asignatura, Comision, Slot
├── data/          # Store en memoria con dataset completo
└── MateriasApplication.java
```

### 🚀 Ejecución

```bash
mvn spring-boot:run
```

URL base: [http://localhost:8080](http://localhost:8080)

Swagger UI: [/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 🤓 Endpoints principales

| Método | Endpoint                    | Descripción                         |
| ------ | --------------------------- | ----------------------------------- |
| GET    | `/api/asignaturas`          | Lista de asignaturas con comisiones |
| GET    | `/api/asignaturas/resumen`  | Solo asignaturas (sin comisiones)   |
| GET    | `/api/asignaturas/{codigo}` | Detalle de asignatura               |
| POST   | `/api/asignaturas`          | Alta (in-memory)                    |
| DELETE | `/api/asignaturas/{codigo}` | Baja                                |
| GET    | `/api/comisiones/{id}`      | Detalle de comisión                 |

Filtros: `q`, `cuat`, `turno`

### 🔗 Integraciones

* Consumido por **ms-horarios**.
* Expuesto por el **API Gateway**.

### 💡 Notas

* Dataset basado en el plan real ISI UTN-FRC.
* Ejemplo práctico de modelo y DTOs.
* Preparado para extender a persistencia real.
