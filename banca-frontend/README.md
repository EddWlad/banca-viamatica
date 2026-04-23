# Banca Frontend - Angular 21

Frontend creado desde cero en Angular 21 para la prueba tecnica, conectado al backend Spring Boot.

## Stack

- Angular 21
- Angular Material
- Formularios reactivos
- Arquitectura por features con componentes standalone

## Requisitos

- Node.js 22+
- npm 11+
- Backend ejecutandose en `http://localhost:8080`

## Estructura

```text
src/app/
  core/
    interceptors/
    services/
  shared/
    components/
    models/
  layouts/
    main-layout/
  features/
    clientes/
      pages/
      components/
      services/
    cuentas/
      pages/
      components/
      services/
    movimientos/
      pages/
      components/
      services/
    reportes/
      pages/
      services/
```

## Configuracion de entorno

Archivo base:

- `src/environments/environment.ts`

Archivo desarrollo:

- `src/environments/environment.development.ts`

Propiedad principal:

```ts
apiBaseUrl: 'http://localhost:8080'
```

## Levantar proyecto

Instalar dependencias:

```bash
npm install
```

Modo desarrollo:

```bash
npm start
```

Build produccion:

```bash
npm run build
```

## Modulos funcionales implementados

- Clientes:
  - listar con paginacion backend
  - crear/editar en modal
  - `clienteId` autogenerado por backend (no ingreso manual)
  - eliminar logico con dialogo de confirmacion
- Cuentas:
  - listar con paginacion backend
  - crear/editar en modal con selector de cliente
  - eliminar logico
- Movimientos:
  - listar con paginacion backend
  - registrar deposito/retiro en modal
  - fecha/hora actual por defecto al crear
  - editar y eliminar logico
  - visualizacion de errores de negocio (`Saldo no disponible`, `Cupo diario excedido`)
- Reportes:
  - consulta por cliente (selector) y rango de fechas
  - visualizacion de cuentas, movimientos y totales

## UX y comportamiento

- Navegacion principal por modulos.
- Feedback con snackbars (no alerts del navegador).
- Manejo global de errores HTTP con interceptor.
- Estados de carga y estados vacios amigables.
- Estilo responsivo para desktop y mobile.

## Endpoints consumidos

- `GET/POST/PUT/DELETE /clientes`
- `GET/POST/PUT/DELETE /cuentas`
- `GET/POST/PUT/DELETE /movimientos`
- `GET /reportes?clienteId=...&fechaInicio=yyyy-MM-dd&fechaFin=yyyy-MM-dd`

## Notas

- El frontend asume respuestas backend en formato:
  - `timestamp`, `status`, `message`, `data`
- Si el backend cambia de host/puerto, ajustar `apiBaseUrl` en environments.
