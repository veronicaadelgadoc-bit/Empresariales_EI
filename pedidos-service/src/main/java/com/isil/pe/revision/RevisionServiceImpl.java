package com.isil.pe.revision;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación transaccional de la revisión.
 *
 * <p>Flujo de {@link #revisar(long, String)} dentro de una sola transacción local (MySQL):</p>
 * <ol>
 *   <li>Validar ID positivo y observación no vacía (antes de tocar la base).</li>
 *   <li>{@code UPDATE pedido SET revisado = TRUE WHERE id = ? AND revisado = FALSE}.</li>
 *   <li>Si afectó 0 filas: 404 si el pedido no existe, 409 si ya estaba revisado.</li>
 *   <li>{@code INSERT INTO pedido_revision}. Si falla (p. ej. restricción única),
 *       la excepción no verificada provoca el rollback del UPDATE del paso 2.</li>
 * </ol>
 *
 * <p>No se llama a Inventario: revisar no altera stock. Por ser una transacción
 * puramente local, {@code @Transactional} sí garantiza atomicidad aquí (a diferencia
 * del registro de pedidos, que incluye una llamada HTTP remota a Jakarta).</p>
 */
@Service
public class RevisionServiceImpl implements RevisionService {

  static final int MAX_OBSERVACION = 500;

  private final RevisionJdbcRepository repository;

  public RevisionServiceImpl(RevisionJdbcRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public RevisionRegistrada revisar(long pedidoId, String observacion) {
    String texto = validar(pedidoId, observacion);

    int filas = repository.marcarRevisado(pedidoId);
    if (filas == 0) {
      if (!repository.existePedido(pedidoId)) {
        throw new PedidoNoEncontradoException(pedidoId);
      }
      throw new RevisionDuplicadaException(pedidoId);
    }

    LocalDateTime fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    try {
      repository.insertarRevision(pedidoId, texto, fecha);
    } catch (DataIntegrityViolationException e) {
      // La restricción única (uk_pedido_revision_pedido) detectó otra revisión
      // (DuplicateKeyException es subclase). Se relanza como 409 y, al ser una
      // excepción no verificada, la transacción se revierte: el UPDATE anterior
      // queda sin efecto.
      throw new RevisionDuplicadaException(pedidoId, e);
    }
    return new RevisionRegistrada(pedidoId, true, texto, fecha);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PedidoRevision> listar(String estado) {
    return repository.listar(EstadoRevision.desde(estado));
  }

  private String validar(long pedidoId, String observacion) {
    if (pedidoId <= 0) {
      throw new RevisionInvalidaException("El ID del pedido debe ser un número positivo.");
    }
    if (observacion == null || observacion.isBlank()) {
      throw new RevisionInvalidaException("La observación es obligatoria.");
    }
    String texto = observacion.trim();
    if (texto.length() > MAX_OBSERVACION) {
      throw new RevisionInvalidaException(
          "La observación no puede superar " + MAX_OBSERVACION + " caracteres.");
    }
    return texto;
  }
}
