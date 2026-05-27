# Ejercicio Final - Quiz Educacional

API REST y aplicación web Spring Boot para gestión de preguntas tipo test (V/F, selección única y múltiple) con juego de preguntas aleatorias, CRUD de productos y administración de usuarios.

## Tecnologías

- **Java 17** + **Spring Boot 3.5.14**
- **Spring Data JPA** + Hibernate 6
- **Spring Security** + JWT (jjwt 0.12.6)
- **Thymeleaf** + **Bootstrap 5** (frontend)
- **H2** (desarrollo) / **MySQL 8** (producción)
- **Docker** y **Docker Compose**
- **SpringDoc OpenAPI** (Swagger UI)
- **Lombok**
- **Maven**
- **GitHub Actions** (CI)

## Requisitos previos

- JDK 17
- Maven 3.9+ (o usar `./mvnw`)
- Docker y Docker Compose (para ejecución con MySQL)
- Git

## Cómo ejecutar en local

### Perfil desarrollo (H2 en memoria)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Acceder a: http://localhost:8080

### Perfil producción (MySQL local)

```bash
# Requiere MySQL corriendo en localhost:3306 con BD 'ejercicio_final'
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

### Variables de entorno útiles

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `JWT_SECRET` | Clave secreta para firmar JWT | `EjercicioFinal2026...` (solo dev) |
| `SPRING_DATASOURCE_URL` | URL de BD en producción | `jdbc:mysql://localhost:3306/ejercicio_final` |
| `SPRING_DATASOURCE_USERNAME` | Usuario BD | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña BD | *(vacía)* |

## Cómo ejecutar con Docker

```bash
# Construir y arrancar (app + MySQL)
docker-compose up --build

# En segundo plano
docker-compose up -d --build

# Detener
docker-compose down

# Eliminar volúmenes (borra datos BD)
docker-compose down -v
```

La app estará en http://localhost:8080 y MySQL en puerto 3306.

## Credenciales

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin` | ADMIN |
| `user` | `user` | USER |

El usuario **ADMIN** puede acceder al panel `/admin` y a todas las funcionalidades.
El usuario **USER** puede acceder a productos, preguntas y al juego quiz.

## Endpoints

### Web (Thymeleaf)

| Ruta | Descripción | Acceso |
|---|---|---|
| `/` | Página principal | Todos |
| `/login` | Inicio de sesión | Todos |
| `/contacto` | Página de contacto | Todos |
| `/productos` | CRUD de productos | Autenticado |
| `/preguntas` | CRUD de preguntas | Autenticado |
| `/quiz/inicio` | Juego de preguntas | Autenticado |
| `/admin` | Panel de administración | ADMIN |

### API REST

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión (devuelve JWT) | No |
| GET | `/api/preguntas` | Listar preguntas (paginado, filtros) | JWT |
| GET | `/api/preguntas/{id}` | Obtener pregunta por ID | JWT |
| POST | `/api/preguntas` | Crear pregunta | JWT |
| PUT | `/api/preguntas/{id}` | Actualizar pregunta | JWT |
| DELETE | `/api/preguntas/{id}` | Eliminar pregunta | JWT |

### Documentación Swagger

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **Consola H2** (solo dev): http://localhost:8080/h2-console

## Estructura del proyecto

```
ejercicio-final/
├── .github/workflows/ci.yml   # Integración continua
├── docker-compose.yml          # Orquestación Docker
├── Dockerfile                  # Imagen multi-stage
├── pom.xml
├── mvnw / mvnw.cmd             # Maven Wrapper
├── src/
│   ├── main/
│   │   ├── java/com/ejerciciofinal/
│   │   │   ├── EjercicioFinalApplication.java
│   │   │   ├── config/          # Security, JWT, DataInitializer
│   │   │   ├── controller/      # Controladores web y REST
│   │   │   ├── dto/             # DTOs y mappers
│   │   │   ├── exceptions/      # Excepciones personalizadas
│   │   │   ├── model/           # Entidades JPA
│   │   │   ├── repository/      # Repositorios JPA
│   │   │   └── service/         # Lógica de negocio
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       ├── application-prod.properties
│   │       ├── data.sql         # Datos iniciales (dev)
│   │       ├── static/          # CSS, JS
│   │       └── templates/       # Thymeleaf
│   └── test/java/               # Tests unitarios
└── target/                      # Compilado (ignorado)
```

## Instrucciones para test

```bash
# Ejecutar todos los tests
./mvnw test

# Ejecutar tests con verbose
./mvnw test -X

# Build completo (test + package)
./mvnv verify
```

Los tests incluyen:
- `EjercicioFinalApplicationTests` — Carga de contexto
- `PreguntaRestControllerTest` — Controller REST (6 tests)
- `PreguntaMapperTest` — Mapper DTOs (8 tests)
- `PreguntaServiceTest` — Lógica de preguntas (8 tests)
- `ProductoServiceTest` — Lógica de productos (6 tests)

## Posibles problemas comunes

### `spring.jpa.open-in-view` warning
Añadir `spring.jpa.open-in-view=false` a `application.properties` si se desea desactivar.

### H2 warning sobre H2Dialect explícito
Eliminar `spring.jpa.properties.hibernate.dialect` de `application-dev.properties` (Spring lo detecta automáticamente).

### MySQL connection refused en Docker
Asegurar que el contenedor MySQL esté healthy antes de que la app arranque (el `depends_on` con `condition: service_healthy` lo gestiona).

### JWT no válido tras reinicio
La clave JWT por defecto es para desarrollo. En producción, establecer `JWT_SECRET` como variable de entorno.

### Puerto 8080 ocupado
Cambiar con `server.port=8081` en `application.properties` o vía `--server.port=8081`.

## Licencia

Proyecto académico sin licencia específica.
