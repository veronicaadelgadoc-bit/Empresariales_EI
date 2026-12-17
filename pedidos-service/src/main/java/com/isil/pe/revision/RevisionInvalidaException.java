package com.isil.pe.revision;

import com.isil.pe.exception.PedidoException;

/** Datos de revisión inválidos (ID no positivo, observación vacía, estado desconocido) -> HTTP 400. */
public class RevisionInvalidaException extends PedidoException {
  public RevisionInvalidaException(String message) {
    super(message);
  }
}
