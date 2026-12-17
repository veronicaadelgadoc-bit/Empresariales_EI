package com.isil.pe.revision;

import java.util.List;

/** Reglas de negocio de la revisión de pedidos (núcleo PA4 migrado a pedidos-service). */
public interface RevisionService {

  /**
   * Revisa un pedido existente y pendiente una sola vez. Actualiza la bandera e
   * inserta la revisión en una única transacción local. No modifica stock.
   *
   * @throws RevisionInvalidaException   ID no positivo u observación vacía/excesiva (400)
   * @throws PedidoNoEncontradoException el pedido no existe (404)
   * @throws RevisionDuplicadaException  el pedido ya estaba revisado (409)
   */
  RevisionRegistrada revisar(long pedidoId, String observacion);

  /**
   * @param estado {@code PENDIENTE}, {@code REVISADO} o {@code null}/vacío para todos
   * @throws RevisionInvalidaException si el estado no es válido (400)
   */
  List<PedidoRevision> listar(String estado);
}
