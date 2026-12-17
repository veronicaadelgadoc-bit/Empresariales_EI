package com.isil.edu.pe.pedidos.reportes.exception;

/** Filtro de estado distinto de PENDIENTE/REVISADO -> HTTP 400. */
public class EstadoRevisionInvalidoException extends RuntimeException {
  public EstadoRevisionInvalidoException(String message) {
    super(message);
  }
}
