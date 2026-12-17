package com.isil.pe.controller.dto;

/** Body de {@code POST /api/v1/pedidos/{id}/revisiones}: {@code {"observacion":"Conforme"}}. */
public record RevisionRequest(String observacion) {
}
