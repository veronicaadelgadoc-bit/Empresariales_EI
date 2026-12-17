package com.isil.edu.pe.spedidos.client.revision;

/**
 * La API respondió un error de negocio (400, 404 o 409). El mensaje ya es
 * comprensible para el usuario y no contiene trazas técnicas.
 */
public class RevisionRechazadaException extends RuntimeException {

  private final int status;

  public RevisionRechazadaException(int status, String message) {
    super(message);
    this.status = status;
  }

  public int getStatus() {
    return status;
  }
}
