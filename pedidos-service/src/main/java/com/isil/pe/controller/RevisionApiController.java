package com.isil.pe.controller;

import com.isil.pe.controller.dto.PedidoRevisionDto;
import com.isil.pe.controller.dto.RevisionRequest;
import com.isil.pe.controller.dto.RevisionResponse;
import com.isil.pe.revision.RevisionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contratos REST de revisión de pedidos.
 *
 * <ul>
 *   <li>{@code POST /api/v1/pedidos/{id}/revisiones} — público mediante Gateway (18080).</li>
 *   <li>{@code GET /api/v1/pedidos/revisiones?estado=} — interno; lo consume
 *       pedidos-reportes-service con RestClient. El Gateway no lo publica.</li>
 * </ul>
 * Los errores se traducen a ProblemDetail en {@link PedidoApiAdvice}.
 */
@RestController
@RequestMapping("/api/v1/pedidos")
public class RevisionApiController {

  private final RevisionService revisionService;

  public RevisionApiController(RevisionService revisionService) {
    this.revisionService = revisionService;
  }

  @PostMapping(value = "/{id}/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<RevisionResponse> revisar(@PathVariable("id") long id,
                                                  @RequestBody RevisionRequest request) {
    RevisionResponse body = RevisionResponse.from(
        revisionService.revisar(id, request.observacion()));
    return ResponseEntity.status(HttpStatus.CREATED).body(body);
  }

  @GetMapping(value = "/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<PedidoRevisionDto> listar(
      @RequestParam(name = "estado", required = false) String estado) {
    return revisionService.listar(estado).stream().map(PedidoRevisionDto::from).toList();
  }
}
