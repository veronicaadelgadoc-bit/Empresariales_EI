package com.isil.edu.pe.spedidos.client.revision.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Respuesta 201 de la revisión. */
@Getter
@Setter
@NoArgsConstructor
public class RevisionResponse {
  private Long pedidoId;
  private boolean revisado;
  private String observacion;
  private LocalDateTime fechaRevision;
}
