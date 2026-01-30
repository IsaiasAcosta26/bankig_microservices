-- BaseDatos.sql
-- DB: postgres (database: bank, user: bank)

CREATE SCHEMA IF NOT EXISTS customer;
CREATE SCHEMA IF NOT EXISTS account;

-- CUSTOMER SERVICE TABLES
CREATE TABLE IF NOT EXISTS customer.cliente (
  cliente_id      BIGSERIAL PRIMARY KEY,
  nombre          VARCHAR(120) NOT NULL,
  genero          VARCHAR(20)  NOT NULL,
  edad            INT          NOT NULL,
  identificacion  VARCHAR(50)  NOT NULL UNIQUE,
  direccion       VARCHAR(200) NOT NULL,
  telefono        VARCHAR(30)  NOT NULL,
  password        VARCHAR(200) NOT NULL,
  estado          BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ACCOUNT SERVICE TABLES
CREATE TABLE IF NOT EXISTS account.client_view (
  cliente_id      BIGINT PRIMARY KEY,
  nombre          VARCHAR(120) NOT NULL,
  estado          BOOLEAN      NOT NULL
);

CREATE TABLE IF NOT EXISTS account.cuenta (
  numero_cuenta   BIGINT PRIMARY KEY,
  tipo_cuenta     VARCHAR(20)  NOT NULL,
  saldo_inicial   NUMERIC(18,2) NOT NULL,
  saldo_disponible NUMERIC(18,2) NOT NULL,
  estado          BOOLEAN      NOT NULL,
  cliente_id      BIGINT       NOT NULL,
  CONSTRAINT fk_cuenta_cliente_view FOREIGN KEY (cliente_id) REFERENCES account.client_view(cliente_id)
);

CREATE TABLE IF NOT EXISTS account.movimiento (
  movimiento_id   BIGSERIAL PRIMARY KEY,
  fecha           DATE         NOT NULL,
  tipo_movimiento VARCHAR(20)  NOT NULL,
  valor           NUMERIC(18,2) NOT NULL,
  saldo           NUMERIC(18,2) NOT NULL,
  numero_cuenta   BIGINT       NOT NULL,
  CONSTRAINT fk_mov_cuenta FOREIGN KEY (numero_cuenta) REFERENCES account.cuenta(numero_cuenta)
);

-- SEED DATA (según guía del enunciado)
INSERT INTO customer.cliente (cliente_id, nombre, genero, edad, identificacion, direccion, telefono, password, estado)
VALUES
 (1,'Jose Lema','M',30,'ID-JOSE-001','Otavalo sn y principal','098254785','1234',TRUE),
 (2,'Marienela Montalvo','F',28,'ID-MARI-002','Amazonas y NNUU','097548965','5678',TRUE),
 (3,'Juan Osorio','M',35,'ID-JUAN-003','13 junio y Equinoccial','098874587','1245',TRUE)
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO account.client_view (cliente_id, nombre, estado)
VALUES
 (1,'Jose Lema',TRUE),
 (2,'Marienela Montalvo',TRUE),
 (3,'Juan Osorio',TRUE)
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO account.cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, cliente_id)
VALUES
 (478758,'AHORROS',2000.00,2000.00,TRUE,1),
 (225487,'CORRIENTE',100.00,100.00,TRUE,2),
 (495878,'AHORROS',0.00,0.00,TRUE,3),
 (496825,'AHORROS',540.00,540.00,TRUE,2),
 (585545,'CORRIENTE',1000.00,1000.00,TRUE,1)
ON CONFLICT (numero_cuenta) DO NOTHING;

-- Movimientos: valores +/-
-- Nota: aquí se insertan movimientos y saldos "post-movimiento" para arrancar el demo.
INSERT INTO account.movimiento (fecha, tipo_movimiento, valor, saldo, numero_cuenta)
VALUES
 ('2022-02-10','RETIRO',-575.00,1425.00,478758),
 ('2022-02-10','DEPOSITO',600.00,700.00,225487),
 ('2022-02-10','DEPOSITO',150.00,150.00,495878),
 ('2022-02-08','RETIRO',-540.00,0.00,496825)
ON CONFLICT DO NOTHING;

-- Ajuste saldos_disponibles según último movimiento (solo para seed)
UPDATE account.cuenta c
SET saldo_disponible = m.saldo
FROM (
  SELECT numero_cuenta, MAX(movimiento_id) AS last_id
  FROM account.movimiento
  GROUP BY numero_cuenta
) last
JOIN account.movimiento m ON m.movimiento_id = last.last_id
WHERE c.numero_cuenta = last.numero_cuenta;
