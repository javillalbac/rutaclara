-- =====================================================================
-- Proyecto: Sistema web para la trazabilidad de entregas de ultima milla
-- Evidencia: GA6-220501096-AA2-EV03 - Script de la base de datos
-- Aprendiz: Jose Anibal Villalba Cortes - Ficha 3336117
-- Motor: MySQL 8 (probado tambien en MariaDB 11.4)
-- Todos los datos de ejemplo son ficticios.
-- =====================================================================

DROP DATABASE IF EXISTS entregas_um;
CREATE DATABASE entregas_um CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE entregas_um;

-- ---------------------------------------------------------------------
-- 1. Seguridad y personas
-- ---------------------------------------------------------------------
CREATE TABLE rol (
  id_rol        TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre        VARCHAR(30)  NOT NULL,
  descripcion   VARCHAR(120) NULL,
  CONSTRAINT pk_rol PRIMARY KEY (id_rol),
  CONSTRAINT uq_rol_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE usuario (
  id_usuario     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_rol         TINYINT UNSIGNED NOT NULL,
  nombre         VARCHAR(80)  NOT NULL,
  correo         VARCHAR(120) NOT NULL,
  clave_hash     VARCHAR(255) NOT NULL,
  activo         BOOLEAN      NOT NULL DEFAULT TRUE,
  creado_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
  CONSTRAINT uq_usuario_correo UNIQUE (correo),
  CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol)
    REFERENCES rol (id_rol) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE repartidor (
  id_usuario     INT UNSIGNED NOT NULL,
  documento      VARCHAR(20)  NOT NULL,
  telefono       VARCHAR(15)  NOT NULL,
  tipo_vehiculo  ENUM('BICICLETA','MOTOCICLETA','AUTOMOVIL','A_PIE') NOT NULL,
  placa          VARCHAR(8)   NULL,
  disponible     BOOLEAN      NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_repartidor PRIMARY KEY (id_usuario),
  CONSTRAINT uq_repartidor_documento UNIQUE (documento),
  CONSTRAINT uq_repartidor_placa UNIQUE (placa),
  CONSTRAINT fk_repartidor_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE cliente (
  id_cliente      INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre          VARCHAR(80)  NOT NULL,
  telefono        VARCHAR(15)  NOT NULL,
  correo          VARCHAR(120) NULL,
  autoriza_datos  BOOLEAN      NOT NULL DEFAULT FALSE,
  CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
  CONSTRAINT uq_cliente_telefono UNIQUE (telefono),
  CONSTRAINT ck_cliente_autoriza CHECK (autoriza_datos IN (0,1))
) ENGINE=InnoDB;

CREATE TABLE direccion (
  id_direccion  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_cliente    INT UNSIGNED NOT NULL,
  departamento  VARCHAR(40)  NOT NULL,
  municipio     VARCHAR(60)  NOT NULL,
  barrio        VARCHAR(60)  NULL,
  detalle       VARCHAR(150) NOT NULL,
  referencia    VARCHAR(150) NULL,
  CONSTRAINT pk_direccion PRIMARY KEY (id_direccion),
  CONSTRAINT uq_direccion_cliente UNIQUE (id_direccion, id_cliente),
  CONSTRAINT fk_direccion_cliente FOREIGN KEY (id_cliente)
    REFERENCES cliente (id_cliente) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. Pedidos y trazabilidad
-- ---------------------------------------------------------------------
CREATE TABLE estado (
  id_estado   TINYINT UNSIGNED NOT NULL,
  codigo      VARCHAR(20) NOT NULL,
  nombre      VARCHAR(40) NOT NULL,
  es_final    BOOLEAN     NOT NULL DEFAULT FALSE,
  CONSTRAINT pk_estado PRIMARY KEY (id_estado),
  CONSTRAINT uq_estado_codigo UNIQUE (codigo)
) ENGINE=InnoDB;

CREATE TABLE producto (
  id_producto  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  sku          VARCHAR(30)   NOT NULL,
  nombre       VARCHAR(100)  NOT NULL,
  precio       DECIMAL(12,2) NOT NULL,
  CONSTRAINT pk_producto PRIMARY KEY (id_producto),
  CONSTRAINT uq_producto_sku UNIQUE (sku),
  CONSTRAINT ck_producto_precio CHECK (precio >= 0)
) ENGINE=InnoDB;

CREATE TABLE pedido (
  id_pedido         INT UNSIGNED NOT NULL AUTO_INCREMENT,
  numero_guia       VARCHAR(20)   NOT NULL,
  id_cliente        INT UNSIGNED  NOT NULL,
  id_direccion      INT UNSIGNED  NOT NULL,
  id_estado_actual  TINYINT UNSIGNED NOT NULL DEFAULT 1,
  forma_pago        ENUM('CONTRAENTREGA','PAGADO') NOT NULL DEFAULT 'CONTRAENTREGA',
  fecha_registro    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_prometida   DATE          NULL,
  observaciones     VARCHAR(200)  NULL,
  CONSTRAINT pk_pedido PRIMARY KEY (id_pedido),
  CONSTRAINT uq_pedido_guia UNIQUE (numero_guia),
  CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente)
    REFERENCES cliente (id_cliente) ON UPDATE CASCADE ON DELETE RESTRICT,
  -- La direccion debe pertenecer al mismo cliente del pedido
  CONSTRAINT fk_pedido_direccion FOREIGN KEY (id_direccion, id_cliente)
    REFERENCES direccion (id_direccion, id_cliente) ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT fk_pedido_estado FOREIGN KEY (id_estado_actual)
    REFERENCES estado (id_estado) ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX ix_pedido_estado (id_estado_actual),
  INDEX ix_pedido_fecha (fecha_registro)
) ENGINE=InnoDB;

CREATE TABLE detalle_pedido (
  id_pedido        INT UNSIGNED  NOT NULL,
  id_producto      INT UNSIGNED  NOT NULL,
  cantidad         SMALLINT UNSIGNED NOT NULL,
  precio_unitario  DECIMAL(12,2) NOT NULL,
  CONSTRAINT pk_detalle PRIMARY KEY (id_pedido, id_producto),
  CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
  CONSTRAINT ck_detalle_precio CHECK (precio_unitario >= 0),
  CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido)
    REFERENCES pedido (id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
    REFERENCES producto (id_producto) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE asignacion (
  id_asignacion     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pedido         INT UNSIGNED NOT NULL,
  id_repartidor     INT UNSIGNED NOT NULL,
  asignado_por      INT UNSIGNED NOT NULL,
  fecha_asignacion  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  activa            BOOLEAN      NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_asignacion PRIMARY KEY (id_asignacion),
  CONSTRAINT fk_asignacion_pedido FOREIGN KEY (id_pedido)
    REFERENCES pedido (id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_asignacion_repartidor FOREIGN KEY (id_repartidor)
    REFERENCES repartidor (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_asignacion_usuario FOREIGN KEY (asignado_por)
    REFERENCES usuario (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX ix_asignacion_repartidor (id_repartidor, activa)
) ENGINE=InnoDB;

CREATE TABLE historial_estado (
  id_historial  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pedido     INT UNSIGNED NOT NULL,
  id_estado     TINYINT UNSIGNED NOT NULL,
  id_usuario    INT UNSIGNED NOT NULL,
  fecha_hora    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  comentario    VARCHAR(200) NULL,
  CONSTRAINT pk_historial PRIMARY KEY (id_historial),
  CONSTRAINT fk_historial_pedido FOREIGN KEY (id_pedido)
    REFERENCES pedido (id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_historial_estado FOREIGN KEY (id_estado)
    REFERENCES estado (id_estado) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX ix_historial_pedido (id_pedido, fecha_hora)
) ENGINE=InnoDB;

CREATE TABLE tipo_novedad (
  id_tipo_novedad  TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre           VARCHAR(50) NOT NULL,
  CONSTRAINT pk_tipo_novedad PRIMARY KEY (id_tipo_novedad),
  CONSTRAINT uq_tipo_novedad UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE novedad (
  id_novedad       INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pedido        INT UNSIGNED NOT NULL,
  id_tipo_novedad  TINYINT UNSIGNED NOT NULL,
  reportada_por    INT UNSIGNED NOT NULL,
  descripcion      VARCHAR(250) NOT NULL,
  fecha_reporte    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_solucion   DATETIME     NULL,
  solucion         VARCHAR(250) NULL,
  CONSTRAINT pk_novedad PRIMARY KEY (id_novedad),
  CONSTRAINT ck_novedad_fechas CHECK (fecha_solucion IS NULL OR fecha_solucion >= fecha_reporte),
  CONSTRAINT fk_novedad_pedido FOREIGN KEY (id_pedido)
    REFERENCES pedido (id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_novedad_tipo FOREIGN KEY (id_tipo_novedad)
    REFERENCES tipo_novedad (id_tipo_novedad) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_novedad_usuario FOREIGN KEY (reportada_por)
    REFERENCES usuario (id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. Datos iniciales (catalogos) y datos ficticios de prueba
-- ---------------------------------------------------------------------
INSERT INTO rol (nombre, descripcion) VALUES
 ('ADMINISTRADOR','Gestiona usuarios y catalogos'),
 ('COORDINADOR','Registra pedidos y asigna entregas'),
 ('REPARTIDOR','Entrega pedidos y reporta novedades');

INSERT INTO estado (id_estado, codigo, nombre, es_final) VALUES
 (1,'REGISTRADO','Registrado',FALSE),
 (2,'ASIGNADO','Asignado',FALSE),
 (3,'EN_RUTA','En ruta',FALSE),
 (4,'NOVEDAD','Con novedad',FALSE),
 (5,'ENTREGADO','Entregado',TRUE),
 (6,'DEVUELTO','Devuelto',TRUE),
 (7,'CANCELADO','Cancelado',TRUE);

INSERT INTO tipo_novedad (nombre) VALUES
 ('Direccion errada'),('Cliente ausente'),('Cliente rechaza el pedido'),
 ('Paquete averiado'),('Problema con el vehiculo');

-- clave_hash de ejemplo: no son contrasenas reales
INSERT INTO usuario (id_rol, nombre, correo, clave_hash) VALUES
 (1,'Admin Demo','admin@ejemplo.com','HASH_DE_EJEMPLO'),
 (2,'Coordinadora Demo','coordina@ejemplo.com','HASH_DE_EJEMPLO'),
 (3,'Repartidor Uno','reparto1@ejemplo.com','HASH_DE_EJEMPLO'),
 (3,'Repartidor Dos','reparto2@ejemplo.com','HASH_DE_EJEMPLO');

INSERT INTO repartidor (id_usuario, documento, telefono, tipo_vehiculo, placa) VALUES
 (3,'DOC-0001','3000000001','MOTOCICLETA','ABC12D'),
 (4,'DOC-0002','3000000002','BICICLETA',NULL);

INSERT INTO cliente (nombre, telefono, correo, autoriza_datos) VALUES
 ('Cliente Ficticio A','3110000001','a@ejemplo.com',TRUE),
 ('Cliente Ficticio B','3110000002',NULL,TRUE),
 ('Cliente Ficticio C','3110000003',NULL,TRUE);

INSERT INTO direccion (id_cliente, departamento, municipio, barrio, detalle, referencia) VALUES
 (1,'Cundinamarca','Girardot','Centro','Calle 1 # 2-3','Porton azul'),
 (2,'Tolima','Ibague','La Pola','Carrera 4 # 5-6',NULL),
 (3,'Cundinamarca','Soacha','San Mateo','Transversal 7 # 8-9','Apto 201');

INSERT INTO producto (sku, nombre, precio) VALUES
 ('SKU-001','Producto de ejemplo 1',45000),
 ('SKU-002','Producto de ejemplo 2',89900),
 ('SKU-003','Producto de ejemplo 3',15500);

INSERT INTO pedido (numero_guia, id_cliente, id_direccion, id_estado_actual, forma_pago, fecha_registro, fecha_prometida) VALUES
 ('UM-000001',1,1,5,'CONTRAENTREGA','2026-11-20 08:15:00','2026-11-21'),
 ('UM-000002',2,2,4,'CONTRAENTREGA','2026-11-21 09:00:00','2026-11-23'),
 ('UM-000003',3,3,1,'PAGADO','2026-11-22 10:30:00','2026-11-24');

INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES
 (1,1,1,45000),(1,3,2,15500),(2,2,1,89900),(3,1,2,45000);

INSERT INTO asignacion (id_pedido, id_repartidor, asignado_por, fecha_asignacion, activa) VALUES
 (1,3,2,'2026-11-20 09:00:00',FALSE),
 (2,4,2,'2026-11-21 10:00:00',TRUE);

INSERT INTO historial_estado (id_pedido, id_estado, id_usuario, fecha_hora, comentario) VALUES
 (1,1,2,'2026-11-20 08:15:00','Pedido creado'),
 (1,2,2,'2026-11-20 09:00:00','Asignado a Repartidor Uno'),
 (1,3,3,'2026-11-20 14:10:00',NULL),
 (1,5,3,'2026-11-20 15:02:00','Recibe el titular'),
 (2,1,2,'2026-11-21 09:00:00','Pedido creado'),
 (2,2,2,'2026-11-21 10:00:00','Asignado a Repartidor Dos'),
 (2,3,4,'2026-11-22 08:30:00',NULL),
 (2,4,4,'2026-11-22 11:45:00','Cliente ausente'),
 (3,1,2,'2026-11-22 10:30:00','Pedido creado');

INSERT INTO novedad (id_pedido, id_tipo_novedad, reportada_por, descripcion, fecha_reporte) VALUES
 (2,2,4,'No responden en la direccion; se reprograma','2026-11-22 11:45:00');

-- ---------------------------------------------------------------------
-- 4. Vista y procedimiento de trazabilidad
-- ---------------------------------------------------------------------
CREATE VIEW vista_seguimiento AS
SELECT p.numero_guia, c.nombre AS cliente, d.municipio, e.nombre AS estado_actual,
       u.nombre AS repartidor, p.fecha_registro, p.fecha_prometida,
       (SELECT SUM(dp.cantidad * dp.precio_unitario)
          FROM detalle_pedido dp WHERE dp.id_pedido = p.id_pedido) AS valor_total
FROM pedido p
JOIN cliente c    ON c.id_cliente = p.id_cliente
JOIN direccion d  ON d.id_direccion = p.id_direccion
JOIN estado e     ON e.id_estado = p.id_estado_actual
LEFT JOIN asignacion a ON a.id_pedido = p.id_pedido AND a.activa = TRUE
LEFT JOIN usuario u    ON u.id_usuario = a.id_repartidor;

DELIMITER $$
-- Cambia el estado de un pedido y deja el registro en el historial (una sola transaccion)
CREATE PROCEDURE cambiar_estado(IN p_pedido INT UNSIGNED, IN p_estado TINYINT UNSIGNED,
                                IN p_usuario INT UNSIGNED, IN p_comentario VARCHAR(200))
BEGIN
  DECLARE v_final BOOLEAN;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
  START TRANSACTION;
  SELECT e.es_final INTO v_final FROM pedido p JOIN estado e ON e.id_estado = p.id_estado_actual
   WHERE p.id_pedido = p_pedido FOR UPDATE;
  IF v_final IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El pedido no existe';
  END IF;
  IF v_final THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El pedido ya tiene un estado final';
  END IF;
  UPDATE pedido SET id_estado_actual = p_estado WHERE id_pedido = p_pedido;
  INSERT INTO historial_estado (id_pedido, id_estado, id_usuario, comentario)
  VALUES (p_pedido, p_estado, p_usuario, p_comentario);
  COMMIT;
END$$
DELIMITER ;
