# Gestor de Tareas — Backend (Spring Boot)

API REST para la gestión de tareas (CRUD) de la prueba técnica de Desarrollador Full Stack. Expone `pending -> in_progress -> done` como flujo de estados, validado tanto en el DTO de entrada como en una regla de negocio explícita (patrón Strategy).

## Tecnologías utilizadas

- Java 21
- Spring Boot 3.3.4 (Web, Data JPA, Validation)
- PostgreSQL 16 (vía Docker Compose)
- springdoc-openapi 2.6.0 (Swagger UI)
- Maven (con Maven Wrapper incluido)
- JUnit 5 + Mockito + AssertJ (tests)

## Instalación

Requisitos: JDK 21, Docker + Docker Compose (para PostgreSQL). No hace falta tener Maven instalado: el proyecto incluye el Maven Wrapper (`mvnw` / `mvnw.cmd`).

```bash
cd task-backend
docker compose up -d
```

Esto levanta dos contenedores:

- `task-backend-postgres` — PostgreSQL en el puerto `5432` (credenciales en `.env.example`).
- `task-backend-pgadmin` — UI web para inspeccionar la base de datos en `http://localhost:5050` (login: `admin@taskbackend.local` / `admin`; al agregar el servidor dentro de pgAdmin, usa `postgres` como host, no `127.0.0.1`, ya que ambos contenedores comparten la red interna de Docker).

## Variables de entorno

Igual que en el frontend, Spring Boot no lee archivos `.env` de forma nativa (a diferencia de Node/Express): la forma idiomática es `application.yml` con placeholders `${VAR:default}`, tomados de variables de entorno reales del sistema operativo. `.env.example` documenta los nombres esperados (los usa también `docker-compose.yml`, que sí carga `.env` automáticamente para configurar Postgres).

| Variable | Default | Uso |
|---|---|---|
| `SERVER_PORT` | `8080` | Puerto de la API |
| `DB_HOST` | `127.0.0.1` | Host de PostgreSQL |
| `DB_PORT` | `5432` | Puerto de PostgreSQL |
| `DB_NAME` | `taskdb` | Base de datos |
| `DB_USER` | `taskuser` | Usuario |
| `DB_PASSWORD` | `taskpass` | Contraseña |

## Ejecución en desarrollo

```bash
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080/api/tasks`. Documentación interactiva (Swagger UI): `http://localhost:8080/swagger-ui.html`.

## Arquitectura

Arquitectura hexagonal (puertos y adaptadores): el dominio no depende de Spring, JPA ni HTTP; toda esa infraestructura depende del dominio, nunca al revés.

```
src/main/java/com/pruebatecnica/taskbackend/
├── domain/                        # Nucleo: sin anotaciones de framework
│   ├── model/                     # Task, TaskStatus (POJOs puros)
│   └── port/
│       ├── in/TaskUseCase.java    # Puerto de entrada (casos de uso)
│       └── out/TaskRepositoryPort.java  # Puerto de salida (persistencia)
│
├── application/                   # Casos de uso + reglas de negocio
│   ├── service/TaskService.java   # Implementa TaskUseCase, orquesta el puerto + la strategy
│   ├── strategy/                  # Patron Strategy: transiciones de estado validas
│   └── exception/                 # TaskNotFoundException, InvalidStatusTransitionException
│
└── infrastructure/                # Adaptadores concretos
    ├── adapter/in/web/            # TaskController, DTOs, mapper, GlobalExceptionHandler
    ├── adapter/out/persistence/   # TaskJpaEntity, TaskJpaRepository, TaskRepositoryAdapter
    └── config/                    # OpenApiConfig (Swagger), WebConfig (CORS)
```

### Cómo se comunican frontend y backend

`TaskController` (adaptador REST) → `TaskUseCase` (puerto, implementado por `TaskService`) → `TaskRepositoryPort` (puerto, implementado por `TaskRepositoryAdapter`) → `TaskJpaRepository` (Spring Data) → PostgreSQL. El frontend Angular consume `http://localhost:8080/api/tasks` vía `HttpClient` (ver `task-frontend`), habilitado por CORS en `WebConfig` para `http://localhost:4200`.

## Decisiones técnicas principales

- **Arquitectura hexagonal con puertos explícitos (`domain/port/in`, `domain/port/out`)**: el dominio (`Task`, `TaskStatus`) es POJO puro, sin `@Entity` ni anotaciones Jackson. Esto permite cambiar de PostgreSQL a cualquier otro almacenamiento, o exponer la API por otro medio que no sea REST, sin tocar la lógica de negocio.
- **Patrón Strategy para transiciones de estado** (`StatusTransitionStrategy` / `SequentialStatusTransitionStrategy`), espejo intencional de la misma estrategia en el frontend: `TaskService` la usa para **rechazar con 400** cualquier intento de saltarse el flujo `pending -> in_progress -> done` (por ejemplo, pasar directo de `pending` a `done`), incluso si alguien llama a la API directamente sin pasar por la UI. Cambiar la política de transición (por ejemplo, permitir cualquier salto) solo requiere sustituir el bean de `StatusTransitionStrategy`.
- **Id generado en el dominio (`UUID.randomUUID()`), no por la base de datos**: la identidad de una tarea se decide en la capa de negocio al crearla (`Task.create()`), no delegada a un `@GeneratedValue` de Hibernate — más alineado con DDD y evita depender de la base de datos para saber el id antes de persistir.
- **`TaskStatus` serializa en minúsculas (`pending`/`in_progress`/`done`)** vía `@JsonValue`/`@JsonCreator`, para que el JSON de la API coincida exactamente con el tipo `TaskStatus` ya definido en el frontend Angular, sin mapeos adicionales en ningún lado.
- **Manejo de errores centralizado con `@RestControllerAdvice`** (`GlobalExceptionHandler`): traduce cada excepción a su código HTTP correcto (400/404/500) y a un `ErrorResponse` uniforme, evitando exponer stack traces o el error por defecto de Spring.
- **PostgreSQL vía Docker Compose** en vez de H2/en memoria: persistencia real, más representativo de un entorno productivo, y ya viene con `pgAdmin` incluido para poder inspeccionar los datos sin depender de un cliente de escritorio.
- **Maven Wrapper incluido**: no depende de tener Maven instalado globalmente; también permite correr la app desde cualquier entorno (en este caso, fue necesario para levantarla desde WSL2/Ubuntu — ver nota de troubleshooting más abajo).

## Funcionalidades implementadas

- CRUD completo de tareas (`GET /api/tasks`, `GET /api/tasks/{id}`, `POST /api/tasks`, `PUT /api/tasks/{id}`, `DELETE /api/tasks/{id}`).
- Códigos de estado HTTP correctos: `200` (listar/obtener/actualizar/eliminar), `201` (crear, con header `Location`), `400` (validación o transición de estado inválida), `404` (tarea no encontrada), `500` (error interno).
- Validación de datos en el servidor (título 1-100 caracteres obligatorio, descripción opcional hasta 500, estado obligatorio y restringido al enum) con mensajes descriptivos por campo.
- Validación de reglas de negocio (transición de estado) vía patrón Strategy, independiente de la validación de formato.
- Manejo de errores robusto y centralizado, sin exponer detalles internos al cliente.
- Documentación interactiva con Swagger/OpenAPI (`/swagger-ui.html`), con ejemplos de request/response documentados también como JavaDoc en los DTOs.
- Tests unitarios de la capa de aplicación (`TaskServiceTest`, con Mockito) y de la capa web (`TaskControllerTest`, con `@WebMvcTest`/MockMvc).
- CORS habilitado para el frontend Angular.

## Posibles mejoras futuras

- Paginación en `GET /api/tasks` si el volumen de tareas crece.
- Migraciones versionadas con Flyway en vez de `ddl-auto: update` (útil para producción/CI).
- Autenticación (mock token o JWT) si se requiere restringir el acceso a la API.
- Tests de integración con Testcontainers (Postgres real en Docker) en vez de solo tests con mocks.
- Exponer explícitamente en la API los "próximos estados válidos" de una tarea (ya calculados internamente por `StatusTransitionStrategy`), para que el frontend no tenga que duplicar esa regla.

## Cómo levantarlo (desde Ubuntu/WSL2)

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Notas de desarrollo / Troubleshooting

### Conectar DBeaver (o cualquier cliente en Windows) a Postgres cuando falla por "Connection reset"

Si el driver PostgreSQL de DBeaver (o cualquier cliente en Windows) falla con `Connection reset` al conectar contra `127.0.0.1:5432` (problema conocido del reenvío de puertos entre Windows y WSL2), usa la IP interna de la VM de WSL2 en vez de `127.0.0.1`/`localhost`.

Para obtenerla, desde la terminal de Ubuntu (WSL2):

```bash
hostname -I | awk '{print $1}'
```

Esa IP cambia cada vez que reinicias WSL2 (`wsl --shutdown`) o el propio Windows, así que hay que volver a consultarla si la conexión deja de funcionar después de un reinicio.
