-- =====================================================================
-- 01_crear_pedidosdb.sql
-- Crea (si no existe) la base pedidosdb y la tabla pedido usada por
-- pedidos-service (JPA, ddl-auto=validate) y pedidos-reportes-service.
-- Ejecutar con un usuario administrador de MySQL 8.x.
-- Es idempotente: puede ejecutarse varias veces.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS pedidosdb
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE pedidosdb;

CREATE TABLE IF NOT EXISTS pedido (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  cliente          VARCHAR(120)  NOT NULL,
  producto_codigo  VARCHAR(30)   NOT NULL,
  producto_nombre  VARCHAR(120)  NOT NULL,
  precio_unitario  DECIMAL(12,2) NOT NULL,
  cantidad         INT           NOT NULL,
  total            DECIMAL(12,2) NOT NULL,
  fecha            DATETIME(6)   NOT NULL,
  CONSTRAINT pk_pedido PRIMARY KEY (id)
) ENGINE = InnoDB;
