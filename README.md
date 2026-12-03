# Veterinaria San Marcos — Backend (veterinaria-service)

API REST con Spring Boot 3.5 (Java 21), Spring Security + JWT, JPA, MySQL, Liquibase y Swagger. Rutas versionadas: `/api/v1`.

## Ejecutar
1. MySQL en `localhost:3306` (usuario `root`; si tiene clave, definir `DB_PASSWORD`).
2. `mvn spring-boot:run` → http://127.0.0.1:8080 · Swagger: http://localhost:8080/swagger-ui.html
3. Pruebas: `mvn test`

## Modelo
usuario → boleta → detalle_boleta ← producto ← categoria (se crea con Liquibase).

## Usuarios iniciales
`admin` / `admin123` (ADMIN) y `vendedor` / `vendedor123` (VENDEDOR).

## Endpoints (resumen)
Autenticación: POST `/api/v1/auth/registro|login|renovar`. Productos y categorías: GET público; POST/PUT/DELETE solo ADMIN. Boletas: POST (CLIENTE, ADMIN); GET (ADMIN, VENDEDOR). Usuarios: GET/POST (ADMIN).
