# Life Tracker · Backend

Backend de una app personal para iOS que monitoriza mi día: **lo que escucho** (Spotify), **lo que como** (fotos analizadas con IA) y **lo que ando** (pasos).
La app iOS solo habla con este backend; las API keys de terceros viven aquí, nunca en el móvil.

## Stack

- Java 21 · Spring Boot 4 · Spring Data JPA · Flyway
- PostgreSQL 17
- Docker y Docker Compose
- Tests con JUnit 5, MockMvc y Testcontainers
- CI/CD con GitHub Actions → imagen en GitHub Container Registry

## Arquitectura

```
iPhone (SwiftUI) ──HTTPS──▶ Spring Boot API ──▶ PostgreSQL
                                   │
                                   ├──▶ Spotify Web API
                                   └──▶ API de IA (análisis de comidas)
```

## Desarrollo en local (Mac)

Requisitos: Java 21, Docker (OrbStack o Docker Desktop).

```bash
# 1. Levantar la base de datos
docker compose up -d db

# 2. Arrancar la API (o desde IntelliJ: LifeTrackerApplication)
./mvnw spring-boot:run

# 3. Probar
curl http://localhost:8080/api/v1/ping
curl http://localhost:8080/actuator/health
```

Todo dentro de Docker: `docker compose up --build`.

## Tests

```bash
./mvnw test     # tests unitarios
./mvnw verify   # + tests de integración con PostgreSQL real (necesita Docker)
```

## Despliegue en el servidor de casa

Cada push a `main` ejecuta los tests y publica la imagen `ghcr.io/luiseloseguiz/life-tracker-backend`.
En el servidor:

```bash
# Solo la primera vez: iniciar sesión en GHCR con un token de GitHub (permiso read:packages)
echo <TOKEN> | docker login ghcr.io -u LuisEloseguiZ --password-stdin

cd deploy
cp .env.example .env   # y cambia la contraseña
docker compose pull && docker compose up -d
```

## Hoja de ruta

- [x] Esqueleto: Spring Boot, PostgreSQL, Flyway, Docker, CI
- [ ] Autenticación con JWT
- [ ] Spotify: guardar el historial de canciones escuchadas
- [ ] Comidas: subir foto y analizarla con IA
- [ ] Pasos: recibir los datos desde la app iOS
- [ ] Despliegue en AWS
