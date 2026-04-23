# Banca - Viamatica (Prueba Tecnica)

Entrega full stack:

- Backend Spring Boot: `banca-backend`
- Frontend Angular 21: `banca-frontend`
- Coleccion Postman: `postman/BancaBackend.postman_collection.json`

## Requisitos

- Java 21
- Node.js 22+ y npm 11+
- Docker Desktop

## Ejecucion rapida (para evaluador)

1. Configurar variables backend:
   - Ir a `banca-backend`
   - Crear `.env` a partir de `.env.example`

2. Levantar MySQL:

```bash
cd banca-backend
docker compose up -d
```

3. Ejecutar backend:

```bash
cd banca-backend
./mvnw spring-boot:run
```

En Windows:

```powershell
cd banca-backend
.\mvnw.cmd spring-boot:run
```

4. Ejecutar frontend:

```bash
cd banca-frontend
npm install
npm start
```

## URLs

- Frontend: `http://localhost:4200`
- Backend API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui/index.html`

## Notas funcionales clave

- `clienteId` se genera automaticamente en backend.
- En frontend, cuentas y reportes usan selector de cliente (no ingreso manual de ID).
- Movimientos propone fecha/hora actual por defecto al crear.
- Seed de datos activo en perfil `dev` (controlado por `APP_SEED_ENABLED`).

## Documentacion por modulo

- Backend: `banca-backend/README.md`
- Frontend: `banca-frontend/README.md`
