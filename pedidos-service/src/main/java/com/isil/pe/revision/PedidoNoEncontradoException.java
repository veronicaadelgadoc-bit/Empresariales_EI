package com.isil.pe.revision;

/** El pedido solicitado no existe -> HTTP 404. */
public class PedidoNoEncontradoException extends RuntimeException {
  public PedidoNoEncontradoException(long pedidoId) {
    super("No existe el pedido con ID " + pedidoId + ".");
  }
}
