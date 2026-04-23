USE banca_db;

-- Caso: intento de retiro sin saldo suficiente (debe responder "Saldo no disponible")
-- POST /movimientos { "numeroCuenta": "495878", "tipoMovimiento": "DEBITO", "valor": 200, "estado": true }

-- Caso: cupo diario excedido (tope diario = 1000)
-- 1) POST /movimientos { "numeroCuenta": "585545", "tipoMovimiento": "DEBITO", "valor": 600, "estado": true }
-- 2) POST /movimientos { "numeroCuenta": "585545", "tipoMovimiento": "DEBITO", "valor": 500, "estado": true }
-- El segundo debe responder "Cupo diario excedido"

-- Consulta sugerida para reporte:
-- GET /reportes?clienteId=CLI-002&fechaInicio=2026-03-01&fechaFin=2026-04-30
