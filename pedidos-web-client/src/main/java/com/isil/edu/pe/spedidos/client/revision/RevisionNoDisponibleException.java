package com.isil.edu.pe.spedidos.client.revision;

/** Gateway o un servicio de la cadena no respondió (5xx, timeout, conexión rechazada). */
public class RevisionNoDisponibleException extends RuntimeException {
  public RevisionNoDisponibleException(String message, Throwable cause) {
    super(message, cause);
  }
}
