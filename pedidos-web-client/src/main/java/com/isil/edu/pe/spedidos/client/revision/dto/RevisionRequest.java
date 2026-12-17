package com.isil.edu.pe.spedidos.client.revision.dto;

/** Body enviado a {@code POST /api/v1/pedidos/{id}/revisiones}. */
public record RevisionRequest(String observacion) {
}
