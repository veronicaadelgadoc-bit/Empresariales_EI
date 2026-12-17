-- =====================================================================
-- 03_usuarios_y_permisos.sql
-- Usuarios de laboratorio con privilegio minimo.
--  * spedidos_app      -> pedidos-service (propietario de pedido y pedido_revision)
--  * spedidos_reportes -> pedidos-reportes-service: SOLO lectura de pedido.
--    No recibe permisos sobre pedido_revision: las revisiones se
--    consultan mediante la API HTTP de pedidos-service (desacoplamiento).
-- Reemplazar <PASSWORD_APP> y <PASSWORD_REPORTES> por valores locales y
-- exportarlos como DB_PASSWORD en cada servicio. No versionar secretos.
-- =====================================================================
CREATE USER IF NOT EXISTS 'spedidos_app'@'localhost' IDENTIFIED BY '<PASSWORD_APP>';
CREATE USER IF NOT EXISTS 'spedidos_reportes'@'localhost' IDENTIFIED BY '<PASSWORD_REPORTES>';

GRANT SELECT, INSERT, UPDATE ON pedidosdb.pedido TO 'spedidos_app'@'localhost';
GRANT SELECT, INSERT, UPDATE ON pedidosdb.pedido_revision TO 'spedidos_app'@'localhost';

GRANT SELECT ON pedidosdb.pedido TO 'spedidos_reportes'@'localhost';

FLUSH PRIVILEGES;
