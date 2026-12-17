package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.stereotype.Component;

/**
 * Resuelve la URL base de pedidos-service en cada solicitud.
 *
 * <ul>
 *   <li>{@code pedidos.api.load-balanced=true}: {@link LoadBalancerClient#choose(String)}
 *       selecciona una instancia UP registrada en Eureka (round-robin por defecto).
 *       Si no hay instancias se responde 503.</li>
 *   <li>{@code false}: se usa {@code pedidos.api.base-url} (diagnóstico local).</li>
 * </ul>
 */
@Component
public class PedidosUriResolver {

  private final ObjectProvider<LoadBalancerClient> loadBalancerClient;
  private final boolean loadBalanced;
  private final String serviceId;
  private final String baseUrl;

  public PedidosUriResolver(
      ObjectProvider<LoadBalancerClient> loadBalancerClient,
      @Value("${pedidos.api.load-balanced:true}") boolean loadBalanced,
      @Value("${pedidos.api.service-id:pedidos-service}") String serviceId,
      @Value("${pedidos.api.base-url:http://localhost:8085}") String baseUrl) {
    this.loadBalancerClient = loadBalancerClient;
    this.loadBalanced = loadBalanced;
    this.serviceId = serviceId;
    this.baseUrl = baseUrl;
  }

  public String baseUrl() {
    if (!loadBalanced) {
      return quitarBarraFinal(baseUrl);
    }
    LoadBalancerClient lb = loadBalancerClient.getIfAvailable();
    ServiceInstance instancia = lb == null ? null : lb.choose(serviceId);
    if (instancia == null) {
      throw new PedidosNoDisponibleException(
          "El servicio de pedidos no está disponible. Intente nuevamente en unos minutos.", null);
    }
    return quitarBarraFinal(instancia.getUri().toString());
  }

  private static String quitarBarraFinal(String url) {
    return url.replaceFirst("/+$", "");
  }
}
