package com.isil.pe.revision;

import java.time.LocalDateTime;

/** Resultado de negocio de una revisión confirmada (commit realizado). */
public record RevisionRegistrada(long pedidoId, boolean revisado, String observacion,
                                 LocalDateTime fechaRevision) {
}
