# Banca Backend - Prueba Tecnica

Backend REST implementado con Java 21 y Spring Boot 3.5.9 para gestionar `Clientes`, `Cuentas`, `Movimientos` y `Reportes` de estado de cuenta.

## Stack

- Java 21
- Maven Wrapper (`mvnw`)
- Spring Boot 3.5.9
- Spring Data JPA / Hibernate
- MySQL 8.4 (Docker Compose)
- H2 para pruebas automatizadas
- OpenAPI (Swagger UI)

## Requisitos previos

- JDK 21 instalado
- Docker + Docker Compose
- Git (opcional)

## Configuracion de variables de entorno

1. En la raiz de `banca-backend`, crear archivo `.env` basado en `.env.example`.
2. Variables usadas:

```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=banca_db
DB_USER=banca_user
DB_PASSWORD=banca_password
DB_ROOT_PASSWORD=banca_root_password
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
JPA_SHOW_SQL=true
DAILY_WITHDRAWAL_LIMIT=1000.00
APP_SEED_ENABLED=true
```

## Levantar MySQL con Docker Compose

Desde `banca-backend`:

```bash
docker compose up -d
```

Para detener:

```bash
docker compose down
```

## Ejecutar backend

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Ejecutar pruebas

```bash
./mvnw test -Dspring.profiles.active=test
```

En Windows:

```powershell
.\mvnw.cmd test "-Dspring.profiles.active=test"
```

## Swagger / OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints principales

- `GET|POST|PUT|DELETE /clientes`
- `GET|POST|PUT|DELETE /cuentas`
- `GET|POST|PUT|DELETE /movimientos`
- `GET /reportes?clienteId={clienteId}&fechaInicio=yyyy-MM-dd&fechaFin=yyyy-MM-dd`

## Reglas de negocio implementadas

- `clienteId` se genera automaticamente al crear cliente (`CLI-0001`, `CLI-0002`, ...).
- Creditos se almacenan positivos.
- Debitos se almacenan negativos.
- Se guarda saldo disponible resultante por movimiento.
- Si no hay saldo suficiente para debito: `Saldo no disponible`.
- Límite diario de retiro configurable (`DAILY_WITHDRAWAL_LIMIT`, default `1000.00`).
- Si se supera el limite diario: `Cupo diario excedido`.

## Soft delete

Se aplica eliminacion logica en:

- `Cliente` (`personas.deleted` + `clientes.estado=false`)
- `Cuenta` (`cuentas.deleted` + `cuentas.estado=false`)
- `Movimiento` (`movimientos.deleted` + `movimientos.estado=false`)

Comportamiento:

- No se realiza borrado fisico.
- Listados normales excluyen eliminados logicamente.
- No se permite operar sobre clientes/cuentas inactivos o eliminados.

## Scripts SQL

Ubicacion: carpeta `database/`

- `01-schema.sql`: creacion de tablas
- `02-seed-data.sql`: inserts iniciales (incluye datos de ejemplo del enunciado)
- `03-business-cases.sql`: guia de casos de negocio para pruebas manuales

## Postman

Coleccion incluida:

- `postman/BancaBackend.postman_collection.json`

Incluye:

- CRUD completo de clientes, cuentas y movimientos
- listados paginados
- casos de error `Saldo no disponible` y `Cupo diario excedido`
- reporte por cliente y rango de fechas

## Notas de arquitectura

- Herencia JPA `Cliente extends Persona` con estrategia `JOINED`.
- Capas separadas: `controller`, `service`, `repository`, `mapper`, `dto`, `exception`, `specification`.
- Validaciones con Bean Validation.
- Manejo global de errores con `@RestControllerAdvice`.
- Filtros + paginacion + ordenamiento en listados.
