# 🔗 Ecosistema UniHelp

> ## Documentación de Microservicios - 🟣 ms-horarios

### 🔍 Propósito

Genera **pre-horarios sin choques** a partir de datos de `ms-materias`, según preferencias de turno y cantidad de días.

### ⚙️ Tecnologías

* Java 21
* Spring Boot 3.5.0
* RestClient (Spring 6)
* OpenAPI (Swagger)
* Lombok

### 🛠️ Estructura

```bash
src/main/java/edu/unihelp/horarios/
├── api/          # Controlador REST
├── clients/      # Cliente RestClient a ms-materias
├── dto/          # DTOs espejo de ms-materias
├── core/         # PlanificadorHorarios (sin choques)
└── config/       # Bean RestClient
```

### 🚀 Ejecución

```bash
mvn spring-boot:run
```

URL base: [http://localhost:8081](http://localhost:8081)

Swagger UI: [/swagger-ui.html](http://localhost:8081/swagger-ui.html)

### 🤓 Endpoint principal

**POST `/api/horarios/sugerir`**
Genera un horario sin superposiciones.

Ejemplo:

```json
{
  "codigos": ["ISI-1AMI","ISI-1AGA","ISI-1AED"],
  "preferencias": { "turnoPreferido": "M", "maxDias": 4 }
}
```

Respuesta:

```json
{
  "items": [
    {"codigo":"ISI-1AMI","comision":"1K1","dia":"LU","desde":"08:00","hasta":"09:30","aula":"A1"}
  ],
  "choques": [],
  "diasTotales": 2,
  "nota": "Plan generado sin choques"
}
```

### 🔗 Integraciones

* Consume `ms-materias` vía RestClient.
* Expuesto por el **gateway**.

### 💡 Notas

* Ejemplo de comunicación entre microservicios.
* Muestra uso de `RestClient` y manejo de errores.
* Permite practicar lógica de optimización básica.