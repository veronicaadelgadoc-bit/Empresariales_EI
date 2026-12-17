package com.isil.pe.revision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * Pruebas de integración con base de prueba H2 y transacciones REALES.
 *
 * <p>La clase NO es {@code @Transactional}: cada llamada al servicio abre y confirma
 * (commit) o revierte (rollback) su propia transacción, igual que en producción.
 * Las aserciones leen la base con un JdbcTemplate independiente después del commit/rollback.</p>
 */
@SpringJUnitConfig(RevisionTestConfig.class)
class RevisionServiceIntegrationTest {

  @Autowired
  private RevisionService revisionService;

  @Autowired
  private JdbcTemplate jdbc;

  @BeforeEach
  void limpiarBase() {
    jdbc.update("DELETE FROM pedido_revision");
    jdbc.update("DELETE FROM pedido");
  }

  @Test
  @DisplayName("El servicio está envuelto por un proxy transaccional de Spring")
  void servicioEsProxyTransaccional() {
    assertThat(AopUtils.isAopProxy(revisionService)).isTrue();
  }

  @Test
  @DisplayName("Revisión válida: commit real actualiza la bandera e inserta una única fila")
  void revisionValidaConfirmaCommitReal() {
    long id = insertarPedido("Ana Torres", false);

    RevisionRegistrada r = revisionService.revisar(id, "  Conforme  ");

    assertThat(r.pedidoId()).isEqualTo(id);
    assertThat(r.revisado()).isTrue();
    assertThat(r.observacion()).isEqualTo("Conforme");
    assertThat(r.fechaRevision()).isNotNull();

    // Lectura posterior al commit, fuera de la transacción del servicio
    assertThat(revisado(id)).isTrue();
    assertThat(filasRevision(id)).isEqualTo(1);
    assertThat(jdbc.queryForObject(
        "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, id))
        .isEqualTo("Conforme");

    List<PedidoRevision> revisados = revisionService.listar("REVISADO");
    assertThat(revisados).extracting(PedidoRevision::pedidoId).containsExactly(id);
  }

  @Test
  @DisplayName("Rollback real: si falla el INSERT tras el UPDATE, el pedido sigue pendiente y sin fila nueva")
  void falloEnInsertRevierteElUpdate() {
    long id = insertarPedido("Luis Rojas", false);
    // Se fuerza el fallo del INSERT: ya existe una fila con el mismo pedido_id
    // (estado inconsistente sembrado a propósito). El UPDATE condicional sí
    // afecta 1 fila, luego el INSERT viola uk_pedido_revision_pedido.
    jdbc.update("INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision) VALUES (?, ?, ?)",
        id, "Fila previa de prueba", Timestamp.valueOf(LocalDateTime.of(2026, 1, 1, 10, 0)));

    assertThatThrownBy(() -> revisionService.revisar(id, "Intento que debe revertirse"))
        .isInstanceOf(RevisionDuplicadaException.class);

    // Estado inicial conservado: el UPDATE fue revertido
    assertThat(revisado(id)).isFalse();
    assertThat(filasRevision(id)).isEqualTo(1);
    assertThat(jdbc.queryForObject(
        "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, id))
        .isEqualTo("Fila previa de prueba");
  }

  @Test
  @DisplayName("Revisión duplicada: 409 de negocio sin cambiar observación ni cantidad de filas")
  void revisionDuplicadaNoModificaDatos() {
    long id = insertarPedido("Marta Díaz", false);
    revisionService.revisar(id, "Primera");

    assertThatThrownBy(() -> revisionService.revisar(id, "Segunda"))
        .isInstanceOf(RevisionDuplicadaException.class);

    assertThat(filasRevision(id)).isEqualTo(1);
    assertThat(jdbc.queryForObject(
        "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, id))
        .isEqualTo("Primera");
  }

  @Test
  @DisplayName("Validaciones e ID inexistente no dejan cambios parciales")
  void validacionesSinCambiosParciales() {
    long id = insertarPedido("Pedro Ruiz", false);

    assertThatThrownBy(() -> revisionService.revisar(id, "   "))
        .isInstanceOf(RevisionInvalidaException.class);
    assertThatThrownBy(() -> revisionService.revisar(0, "Conforme"))
        .isInstanceOf(RevisionInvalidaException.class);
    assertThatThrownBy(() -> revisionService.revisar(999_999, "Conforme"))
        .isInstanceOf(PedidoNoEncontradoException.class);

    assertThat(revisado(id)).isFalse();
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM pedido_revision", Integer.class)).isZero();
  }

  @Test
  @DisplayName("Listado filtrado: PENDIENTE, REVISADO, sin filtro y estado inválido")
  void listadoFiltrado() {
    long pendiente = insertarPedido("Cliente Pendiente", false);
    long revisado = insertarPedido("Cliente Revisado", false);
    revisionService.revisar(revisado, "Conforme");

    List<PedidoRevision> pendientes = revisionService.listar("PENDIENTE");
    assertThat(pendientes).extracting(PedidoRevision::pedidoId).containsExactly(pendiente);
    assertThat(pendientes.get(0).observacion()).isNull();
    assertThat(pendientes.get(0).fechaRevision()).isNull();

    assertThat(revisionService.listar("revisado"))
        .extracting(PedidoRevision::pedidoId).containsExactly(revisado);
    assertThat(revisionService.listar(null)).hasSize(2);

    assertThatThrownBy(() -> revisionService.listar("ANULADO"))
        .isInstanceOf(RevisionInvalidaException.class);
  }

  private long insertarPedido(String cliente, boolean revisado) {
    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbc.update(con -> {
      var ps = con.prepareStatement("""
          INSERT INTO pedido (cliente, producto_codigo, producto_nombre, precio_unitario,
                              cantidad, total, fecha, revisado)
          VALUES (?, 'TEC-001', 'Teclado', 120.00, 2, 240.00, ?, ?)
          """, Statement.RETURN_GENERATED_KEYS);
      ps.setString(1, cliente);
      ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
      ps.setBoolean(3, revisado);
      return ps;
    }, keyHolder);
    return keyHolder.getKey().longValue();
  }

  private boolean revisado(long id) {
    return Boolean.TRUE.equals(
        jdbc.queryForObject("SELECT revisado FROM pedido WHERE id = ?", Boolean.class, id));
  }

  private int filasRevision(long id) {
    return jdbc.queryForObject(
        "SELECT COUNT(*) FROM pedido_revision WHERE pedido_id = ?", Integer.class, id);
  }
}
