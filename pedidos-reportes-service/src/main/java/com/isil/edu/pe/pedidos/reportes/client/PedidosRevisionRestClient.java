package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import java.util.List;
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
 * Cliente HTTP (RestClient) de la API interna de revisiones de pedidos-service.
 *
 * <p>Reportes ya no lee {@code pedido_revision} con JDBC: consume el contrato JSON
 * del servicio propietario. Traducción de errores:</p>
 * <ul>
 *   <li>HTTP 400 de Pedidos -> {@link EstadoRevisionInvalidoException} (400).</li>
 *   <li>Otro código de error, timeout, conexión rechazada o ninguna instancia en
 *       Eureka -> {@link PedidosNoDisponibleException} (503).</li>
 * </ul>
 * No hay reintentos automáticos.
 */
@Component
public class PedidosRevisionRestClient implements PedidosRevisionClient {

  private static final Logger log = LoggerFactory.getLogger(PedidosRevisionRestClient.class);
  static final String RUTA = "/api/v1/pedidos/revisiones";

  private final RestClient restClient;
  private final PedidosUriResolver uriResolver;

  public PedidosRevisionRestClient(@Qualifier("pedidosHttpClient") RestClient restClient,
                                   PedidosUriResolver uriResolver) {
    this.restClient = restClient;
    this.uriResolver = uriResolver;
  }

  @Override
  public List<PedidoRevisionResponse> listarRevisiones(String estado) {
    String endpoint = uriResolver.baseUrl() + RUTA;
    try {
      RestClient.RequestHeadersSpec<?> request = (estado == null || estado.isBlank())
          ? restClient.get().uri(endpoint)
          : restClient.get().uri(endpoint + "?estado={estado}", estado.trim());

      List<PedidoRevisionResponse> body = request
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(new ParameterizedTypeReference<List<PedidoRevisionResponse>>() { });
      return body == null ? List.of() : body;

    } catch (RestClientResponseException e) {
      if (e.getStatusCode().value() == 400) {
        throw new EstadoRevisionInvalidoException(
            "Estado inválido: use PENDIENTE, REVISADO o no envíe el parámetro estado.");
      }
      log.error("pedidos-service respondió HTTP {} en GET {}", e.getStatusCode().value(), RUTA);
      throw noDisponible(e);
    } catch (RestClientException e) {
      log.error("pedidos-service no disponible en GET {}: {}", RUTA, e.getClass().getSimpleName());
      throw noDisponible(e);
    }
  }

  private static PedidosNoDisponibleException noDisponible(Exception cause) {
    return new PedidosNoDisponibleException(
        "El servicio de pedidos no está disponible. Intente nuevamente en unos minutos.", cause);
  }
}
