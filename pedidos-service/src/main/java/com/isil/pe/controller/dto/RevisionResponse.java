package com.isil.pe.controller.dto;

import com.isil.pe.revision.RevisionRegistrada;
import java.time.LocalDateTime;

/** Respuesta 201 de la revisión. */
public record RevisionResponse(long pedidoId, boolean revisado, String observacion,
                               LocalDateTime fechaRevision) {

  public static RevisionResponse from(RevisionRegistrada r) {
    return new RevisionResponse(r.pedidoId(), r.revisado(), r.observacion(), r.fechaRevision());
  }
}
