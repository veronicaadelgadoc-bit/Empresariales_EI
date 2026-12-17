package com.isil.pe.revision;

import java.util.Locale;

/**
 * Filtro de consulta de revisiones.
 *
 * <p>{@code null} (sin filtro) devuelve todos los pedidos; los valores
 * válidos son {@code PENDIENTE} y {@code REVISADO} (sin distinguir
 * mayúsculas). Cualquier otro valor produce HTTP 400.</p>
 */
public enum EstadoRevision {
  PENDIENTE,
  REVISADO;

  /**
   * Convierte el parámetro de consulta en un filtro.
   *
   * @param valor texto recibido en {@code ?estado=}
   * @return el estado, o {@code null} si no se envió filtro
   * @throws RevisionInvalidaException si el valor no es reconocido
   */
  public static EstadoRevision desde(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    try {
      return EstadoRevision.valueOf(valor.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new RevisionInvalidaException(
          "Estado inválido: use PENDIENTE, REVISADO o no envíe el parámetro estado.");
    }
  }
}
