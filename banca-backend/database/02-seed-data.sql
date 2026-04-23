USE banca_db;

INSERT INTO personas (id, nombre, genero, edad, identificacion, direccion, telefono, deleted) VALUES
(1, 'Jose Lema', 'MASCULINO', 35, '1104680136', 'Otavalo sn y principal', '098254785', FALSE),
(2, 'Mariana Montalvo', 'FEMENINO', 30, '1718137159', 'Amazonas y NNUU', '0987654321', FALSE),
(3, 'Juan Osorio', 'MASCULINO', 41, '0502552552', '13 junio y Equinoccial', '098874587', FALSE),
(4, 'Leyner Rivera', 'MASCULINO', 28, '1709998887', 'Otavalo sn y principal', '0987654322', FALSE);

INSERT INTO clientes (persona_id, cliente_id, contrasena, estado) VALUES
(1, 'CLI-001', '1234', TRUE),
(2, 'CLI-002', '5789', TRUE),
(3, 'CLI-003', '1245', TRUE),
(4, 'CLI-004', '0856', TRUE);

INSERT INTO cuentas (id, numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, deleted, cliente_id_fk) VALUES
(1, '478758', 'AHORRO', 2000.00, 1425.00, TRUE, FALSE, 1),
(2, '225487', 'CORRIENTE', 100.00, 700.00, TRUE, FALSE, 2),
(3, '495878', 'AHORRO', 0.00, 150.00, TRUE, FALSE, 3),
(4, '496825', 'AHORRO', 540.00, 0.00, TRUE, FALSE, 4),
(5, '585545', 'CORRIENTE', 1000.00, 1000.00, TRUE, FALSE, 1);

INSERT INTO movimientos (id, fecha, tipo_movimiento, valor, saldo, estado, deleted, cuenta_id_fk) VALUES
(1, '2026-04-01 10:00:00', 'DEBITO', -575.00, 1425.00, TRUE, FALSE, 1),
(2, '2026-04-01 11:00:00', 'CREDITO', 600.00, 700.00, TRUE, FALSE, 2),
(3, '2026-04-01 12:00:00', 'CREDITO', 150.00, 150.00, TRUE, FALSE, 3),
(4, '2026-03-25 08:30:00', 'DEBITO', -540.00, 0.00, TRUE, FALSE, 4);

ALTER TABLE personas AUTO_INCREMENT = 10;
ALTER TABLE cuentas AUTO_INCREMENT = 10;
ALTER TABLE movimientos AUTO_INCREMENT = 10;
