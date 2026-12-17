package com.isil.edu.pe.spedidos.client.revision;

import com.isil.edu.pe.spedidos.client.revision.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionPedidoResponse;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionRequest;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionResponse;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Cliente HTTP de supervisión. Usa el bean {@code pedidosGatewayClient}
 * (base URL = {@code services.gateway.base-url}); Web nunca llama directo a
 * Pedidos, Reportes ni MySQL.
 *
 * <p>Errores 400/404/409 se convierten en {@link RevisionRechazadaException} con
 * mensajes para el usuario; el resto en {@link RevisionNoDisponibleException}.
 * Las trazas técnicas solo se registran en el log. No se reintenta el POST.</p>
 */
@Component
public class RevisionRestClient implements RevisionClient {

  private static final Logger log = LoggerFactory.getLogger(RevisionRestClient.class);

  private final RestClient http;

  public RevisionRestClient(@Qualifier("pedidosGatewayClient") RestClient http) {
    this.http = http;
  }

  @Override
  public List<RevisionPedidoResponse> listarRevisiones(String estado) {
    try {
      RestClient.RequestHeadersSpec<?> request = (estado == null || estado.isBlank())
          ? http.get().uri("/api/v1/reportes/revisiones")
          : http.get().uri("/api/v1/reportes/revisiones?estado={estado}", estado.trim());
      List<RevisionPedidoResponse> body = request
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(new ParameterizedTypeReference<List<RevisionPedidoResponse>>() { });
      return body == null ? List.of() : body;
    } catch (RestClientResponseException e) {
      if (e.getStatusCode().value() == 400) {
        throw new RevisionRechazadaException(400,
            "Filtro inválido. Seleccione Pendientes, Revisados o Todos.");
      }
      throw noDisponible("GET revisiones", e);
    } catch (RestClientException e) {
      throw noDisponible("GET revisiones", e);
    }
  }

  @Override
  public EstadisticasRevisionResponse obtenerEstadisticas() {
    try {
      EstadisticasRevisionResponse body = http.get()
          .uri("/api/v1/reportes/estadisticas/revisiones")
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(EstadisticasRevisionResponse.class);
      if (body == null) {
        throw new RevisionNoDisponibleException("Resumen de revisiones no disponible.", null);
      }
      return body;
    } catch (RestClientException e) {
      throw noDisponible("GET estadisticas", e);
    }
  }

  @Override
  public RevisionResponse revisar(long pedidoId, String observacion) {
    try {
      RevisionResponse body = http.post()
          .uri("/api/v1/pedidos/{id}/revisiones", pedidoId)
          .contentType(MediaType.APPLICATION_JSON)
          .accept(MediaType.APPLICATION_JSON)
          .body(new RevisionRequest(observacion))
          .retrieve()
          .body(RevisionResponse.class);
      if (body == null) {
        throw new RevisionNoDisponibleException(
            "Resultado no confirmado. Consulte la lista antes de volver a revisar.", null);
      }
      return body;
    } catch (RestClientResponseException e) {
      int status = e.getStatusCode().value();
      throw switch (status) {
        case 400 -> new RevisionRechazadaException(400,
            detalle(e, "Datos inválidos: la observación es obligatoria."));
        case 404 -> new RevisionRechazadaException(404,
            "El pedido #" + pedidoId + " no existe.");
        case 409 -> new RevisionRechazadaException(409,
            "El pedido #" + pedidoId + " ya fue revisado; no se registró otra revisión.");
        default -> noDisponible("POST revision", e);
      };
    } catch (RestClientException e) {
      // Timeout incluido: el resultado es incierto y NO se reintenta automáticamente.
      log.error("Revisión del pedido {} sin confirmar: {}", pedidoId, e.getClass().getSimpleName());
      throw new RevisionNoDisponibleException(
          "Resultado no confirmado. Consulte la lista antes de volver a revisar.", e);
    }
  }

  /** Usa el "detail" del ProblemDetail de Pedidos (mensajes de negocio propios, sin trazas). */
  private static String detalle(RestClientResponseException e, String porDefecto) {
    try {
      Map<?, ?> problema = e.getResponseBodyAs(Map.class);
      Object detail = problema == null ? null : problema.get("detail");
      return detail instanceof String s && !s.isBlank() ? s : porDefecto;
    } catch (RuntimeException ignored) {
      return porDefecto;
    }
  }

  private static RevisionNoDisponibleException noDisponible(String operacion, Exception e) {
    log.error("Error de integración en {} mediante Gateway: {}", operacion,
        e.getClass().getSimpleName());
    log.debug("Detalle técnico", e);
    return new RevisionNoDisponibleException(
        "La supervisión de pedidos no está disponible en este momento.", e);
  }
}
