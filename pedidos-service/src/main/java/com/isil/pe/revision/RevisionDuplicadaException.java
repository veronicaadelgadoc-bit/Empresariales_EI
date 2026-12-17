package com.isil.pe.revision;

/** El pedido ya fue revisado (o perdió la carrera ante otra solicitud concurrente) -> HTTP 409. */
public class RevisionDuplicadaException extends RuntimeException {
  public RevisionDuplicadaException(long pedidoId) {
    super("El pedido " + pedidoId + " ya fue revisado; una revisión no puede repetirse.");
  }

  public RevisionDuplicadaException(long pedidoId, Throwable cause) {
    super("El pedido " + pedidoId + " ya fue revisado; una revisión no puede repetirse.", cause);
  }
}
