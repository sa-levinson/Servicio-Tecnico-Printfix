-- =====================================================================
-- Servicio Técnico PrintFix - Base de datos (MySQL 8 / MariaDB de XAMPP)
--
-- Crea DESDE CERO la base de datos printfix, sus tablas y datos de
-- ejemplo. Puedes ejecutarlo las veces que quieras: siempre deja todo
-- limpio y listo.
--
-- XAMPP / phpMyAdmin: pestaña "Importar" (sin seleccionar ninguna base)
--                     -> elegir este archivo -> Importar.
-- MySQL Workbench:    File > Open SQL Script -> rayo (Execute).
--
-- Modelo (ver docs/modelo_entidad_relacion.png):
--   tipo_servicio 1 ──< orden >── 1 cliente
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS printfix;
CREATE DATABASE printfix CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE printfix;

-- Catálogo de tipos de servicio
CREATE TABLE tipo_servicio (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_servicio PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_servicio_descripcion UNIQUE (descripcion)
) ENGINE = InnoDB;

-- Clientes (un cliente puede tener muchas órdenes)
CREATE TABLE cliente (
    id        INT          NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(80)  NOT NULL,
    telefono  VARCHAR(13)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_telefono UNIQUE (telefono)
) ENGINE = InnoDB;

-- Órdenes de servicio.
-- tipo_impresora y limpieza_cabezal se usan solo para Mantención;
-- repuesto_original se usa solo para Reparación.
CREATE TABLE orden (
    id                 INT           NOT NULL AUTO_INCREMENT,
    id_tipo            INT           NOT NULL,
    id_cliente         INT           NOT NULL,
    descripcion_falla  VARCHAR(200)  NOT NULL,
    dias_entrega       INT           NOT NULL,
    tipo_impresora     VARCHAR(30)   NULL,
    limpieza_cabezal   BOOLEAN       NULL,
    repuesto_original  BOOLEAN       NULL,
    CONSTRAINT pk_orden PRIMARY KEY (id),
    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_servicio (id_tipo),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_orden_dias_entrega CHECK (dias_entrega > 0)
) ENGINE = InnoDB;

-- Tipos (obligatorios: sin estas dos filas no se puede registrar nada)
INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES (1, 'Mantención');
INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES (2, 'Reparación');

-- Clientes de ejemplo
INSERT INTO cliente (id, nombre, telefono) VALUES (1, 'Daniela Rojas', '912345678');
INSERT INTO cliente (id, nombre, telefono) VALUES (2, 'Pedro Soto', '987654321');
INSERT INTO cliente (id, nombre, telefono) VALUES (3, 'Comercial Andes Ltda.', '223456789');
INSERT INTO cliente (id, nombre, telefono) VALUES (4, 'Camila Muñoz', '956781234');

-- Órdenes de ejemplo
INSERT INTO orden (id_tipo, id_cliente, descripcion_falla, dias_entrega, tipo_impresora, limpieza_cabezal)
VALUES (1, 1, 'Imprime con manchas y rayas', 3, 'Tinta', TRUE);

INSERT INTO orden (id_tipo, id_cliente, descripcion_falla, dias_entrega, tipo_impresora, limpieza_cabezal)
VALUES (1, 2, 'Mantención preventiva anual', 5, 'Láser', FALSE);

INSERT INTO orden (id_tipo, id_cliente, descripcion_falla, dias_entrega, tipo_impresora, limpieza_cabezal)
VALUES (1, 3, 'Atasco frecuente de papel', 7, 'Multifuncional', TRUE);

INSERT INTO orden (id_tipo, id_cliente, descripcion_falla, dias_entrega, repuesto_original)
VALUES (2, 4, 'No enciende, posible fuente quemada', 10, TRUE);

INSERT INTO orden (id_tipo, id_cliente, descripcion_falla, dias_entrega, repuesto_original)
VALUES (2, 1, 'Rodillo de arrastre roto', 4, FALSE);

-- Verificación: debe mostrar 5 órdenes con su cliente
SELECT o.id, t.descripcion AS tipo_servicio, c.nombre AS cliente, c.telefono,
       o.descripcion_falla, o.dias_entrega
FROM orden o
JOIN tipo_servicio t ON t.id_tipo = o.id_tipo
JOIN cliente c ON c.id = o.id_cliente
ORDER BY o.id;
