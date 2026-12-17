package com.isil.pe.controller;

import com.isil.pe.exception.PedidoException;
import com.isil.pe.inventario.InventarioNoDisponibleException;
import com.isil.pe.revision.PedidoNoEncontradoException;
import com.isil.pe.revision.RevisionDuplicadaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Traduce excepciones de negocio a respuestas HTTP con ProblemDetail (RFC 9457).
 * Conserva los manejadores del proyecto base (400 negocio, 503 inventario) y agrega
 * los de revisión (404, 409) y los de solicitudes mal formadas (400).
 * Ninguna respuesta incluye trazas técnicas.
 */
@RestControllerAdvice
public class PedidoApiAdvice {

  @ExceptionHandler(PedidoException.class)
  ProblemDetail negocio(PedidoException e) {
    return problema(HttpStatus.BAD_REQUEST, "Solicitud inválida", e.getMessage());
  }

  @ExceptionHandler(PedidoNoEncontradoException.class)
  ProblemDetail noEncontrado(PedidoNoEncontradoException e) {
    return problema(HttpStatus.NOT_FOUND, "Pedido no encontrado", e.getMessage());
  }

  @ExceptionHandler(RevisionDuplicadaException.class)
  ProblemDetail duplicado(RevisionDuplicadaException e) {
    return problema(HttpStatus.CONFLICT, "Revisión duplicada", e.getMessage());
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  ProblemDetail tipoInvalido(MethodArgumentTypeMismatchException e) {
    return problema(HttpStatus.BAD_REQUEST, "Solicitud inválida",
        "El parámetro '" + e.getName() + "' tiene un formato inválido.");
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ProblemDetail cuerpoInvalido(HttpMessageNotReadableException e) {
    return problema(HttpStatus.BAD_REQUEST, "Solicitud inválida",
        "El cuerpo JSON es obligatorio y debe tener el formato {\"observacion\":\"...\"}.");
  }

  @ExceptionHandler(InventarioNoDisponibleException.class)
  ProblemDetail inventario(InventarioNoDisponibleException e) {
    return problema(HttpStatus.SERVICE_UNAVAILABLE, "Inventario no disponible",
        "Inventario no disponible; si se inició una reserva, comprobar su resultado antes de repetir.");
  }

  private static ProblemDetail problema(HttpStatus status, String titulo, String detalle) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalle);
    problem.setTitle(titulo);
    return problem;
  }
}
