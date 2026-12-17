package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.revision.RevisionClient;
import com.isil.edu.pe.spedidos.client.revision.RevisionNoDisponibleException;
import com.isil.edu.pe.spedidos.client.revision.RevisionRechazadaException;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Vista de supervisión de pedidos.
 *
 * <ul>
 *   <li>{@code GET /supervision/pedidos?estado=} — OPERADOR y CONSULTA.</li>
 *   <li>{@code POST /supervision/pedidos/{id}/revisar} — solo OPERADOR, con CSRF.
 *       Llama al Gateway y aplica PRG (redirect) ante éxito.</li>
 * </ul>
 * Las reglas (pendiente, una sola vez, observación obligatoria) viven en
 * pedidos-service; aquí solo se presentan los resultados.
 */
@Controller
@RequestMapping("/supervision/pedidos")
public class SupervisionPedidoController {

  static final String VISTA = "supervision-pedidos";

  private final RevisionClient revisionClient;

  public SupervisionPedidoController(RevisionClient revisionClient) {
    this.revisionClient = revisionClient;
  }

  @GetMapping
  public String listar(@RequestParam(name = "estado", defaultValue = "") String estado,
                       Model model, HttpServletResponse response, Authentication authentication) {
    try {
      cargarVista(model, estado, authentication);
      return VISTA;
    } catch (RevisionRechazadaException e) {
      response.setStatus(HttpStatus.BAD_REQUEST.value());
      model.addAttribute("error", e.getMessage());
      return cargarSinFiltro(model, response, authentication);
    } catch (RevisionNoDisponibleException e) {
      return noDisponible(model, response, e);
    }
  }

  @PostMapping("/{id}/revisar")
  public String revisar(@PathVariable("id") String id,
                        @RequestParam(name = "observacion", defaultValue = "") String observacion,
                        @RequestParam(name = "estado", defaultValue = "") String estado,
                        Model model, HttpServletResponse response, Authentication authentication,
                        RedirectAttributes redirectAttributes) {
    long pedidoId;
    try {
      pedidoId = Long.parseLong(id);
    } catch (NumberFormatException e) {
      return rechazo(model, response, authentication, estado, HttpStatus.BAD_REQUEST.value(),
          "El identificador del pedido es inválido.", id, observacion);
    }
    try {
      RevisionResponse r = revisionClient.revisar(pedidoId, observacion);
      redirectAttributes.addFlashAttribute("exito",
          "Pedido #" + r.getPedidoId() + " revisado correctamente.");
      if (!estado.isBlank()) {
        redirectAttributes.addAttribute("estado", estado);
      }
      return "redirect:/supervision/pedidos";
    } catch (RevisionRechazadaException e) {
      return rechazo(model, response, authentication, estado, e.getStatus(), e.getMessage(),
          id, observacion);
    } catch (RevisionNoDisponibleException e) {
      return noDisponible(model, response, e);
    }
  }

  private String rechazo(Model model, HttpServletResponse response, Authentication authentication,
                         String estado, int status, String mensaje, String id, String observacion) {
    response.setStatus(status);
    model.addAttribute("error", mensaje);
    model.addAttribute("pedidoConError", id);
    model.addAttribute("observacionIngresada", observacion);
    try {
      cargarVista(model, estado, authentication);
      return VISTA;
    } catch (RevisionRechazadaException e) {
      return cargarSinFiltro(model, response, authentication);
    } catch (RevisionNoDisponibleException e) {
      return noDisponible(model, response, e);
    }
  }

  private String cargarSinFiltro(Model model, HttpServletResponse response,
                                 Authentication authentication) {
    try {
      cargarVista(model, "", authentication);
      return VISTA;
    } catch (RuntimeException e) {
      return noDisponible(model, response, e);
    }
  }

  private void cargarVista(Model model, String estado, Authentication authentication) {
    String filtro = estado == null ? "" : estado.trim().toUpperCase(Locale.ROOT);
    model.addAttribute("revisiones", revisionClient.listarRevisiones(filtro));
    model.addAttribute("resumen", revisionClient.obtenerEstadisticas());
    model.addAttribute("estado", filtro);
    model.addAttribute("puedeRevisar", esOperador(authentication));
  }

  private static boolean esOperador(Authentication authentication) {
    return authentication != null && authentication.getAuthorities().stream()
        .anyMatch(a -> "ROLE_OPERADOR".equals(a.getAuthority()));
  }

  private static String noDisponible(Model model, HttpServletResponse response, RuntimeException e) {
    response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
    model.addAttribute("error", e instanceof RevisionNoDisponibleException
        ? e.getMessage()
        : "La supervisión de pedidos no está disponible en este momento.");
    return "error";
  }
}
