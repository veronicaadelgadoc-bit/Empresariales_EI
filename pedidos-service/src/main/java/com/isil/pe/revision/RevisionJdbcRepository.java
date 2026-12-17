package com.isil.pe.revision;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Acceso JDBC parametrizado a {@code pedido.revisado} y {@code pedido_revision}.
 *
 * <p>Todas las sentencias usan parámetros posicionales ({@code ?}); nunca se
 * concatena entrada del usuario. Este repositorio no abre transacciones:
 * participa en la transacción iniciada por {@link RevisionServiceImpl}.</p>
 */
@Repository
public class RevisionJdbcRepository {

  private static final String SQL_MARCAR_REVISADO =
      "UPDATE pedido SET revisado = TRUE WHERE id = ? AND revisado = FALSE";

  private static final String SQL_EXISTE_PEDIDO =
      "SELECT COUNT(*) FROM pedido WHERE id = ?";

  private static final String SQL_INSERTAR_REVISION =
      "INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision) VALUES (?, ?, ?)";

  private static final String SQL_LISTAR = """
      SELECT p.id AS pedido_id, p.cliente, p.producto_codigo, p.total, p.revisado,
             r.observacion, r.fecha_revision
      FROM pedido p
      LEFT JOIN pedido_revision r ON r.pedido_id = p.id
      """;

  private static final String ORDEN = " ORDER BY p.id DESC";

  private static final RowMapper<PedidoRevision> MAPPER = RevisionJdbcRepository::mapear;

  private final JdbcTemplate jdbcTemplate;

  public RevisionJdbcRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Actualización condicional: solo cambia pedidos existentes y pendientes.
   * Ante dos solicitudes concurrentes, InnoDB bloquea la fila y la segunda
   * re-evalúa {@code revisado = FALSE}, por lo que afecta 0 filas.
   *
   * @return filas afectadas (1 = marcado; 0 = inexistente o ya revisado)
   */
  public int marcarRevisado(long pedidoId) {
    return jdbcTemplate.update(SQL_MARCAR_REVISADO, pedidoId);
  }

  public boolean existePedido(long pedidoId) {
    Integer total = jdbcTemplate.queryForObject(SQL_EXISTE_PEDIDO, Integer.class, pedidoId);
    return total != null && total > 0;
  }

  public int insertarRevision(long pedidoId, String observacion, LocalDateTime fechaRevision) {
    return jdbcTemplate.update(SQL_INSERTAR_REVISION, pedidoId, observacion,
        Timestamp.valueOf(fechaRevision));
  }

  /**
   * @param estado filtro; {@code null} devuelve todos los pedidos
   */
  public List<PedidoRevision> listar(EstadoRevision estado) {
    if (estado == null) {
      return jdbcTemplate.query(SQL_LISTAR + ORDEN, MAPPER);
    }
    boolean revisado = estado == EstadoRevision.REVISADO;
    return jdbcTemplate.query(SQL_LISTAR + " WHERE p.revisado = ?" + ORDEN, MAPPER, revisado);
  }

  private static PedidoRevision mapear(ResultSet rs, int rowNum) throws SQLException {
    Timestamp fecha = rs.getTimestamp("fecha_revision");
    return new PedidoRevision(
        rs.getLong("pedido_id"),
        rs.getString("cliente"),
        rs.getString("producto_codigo"),
        rs.getBigDecimal("total"),
        rs.getBoolean("revisado"),
        rs.getString("observacion"),
        fecha == null ? null : fecha.toLocalDateTime());
  }
}
