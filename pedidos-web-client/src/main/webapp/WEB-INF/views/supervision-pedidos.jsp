<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Supervisión de Pedidos - ISIL</title>
    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">
</head>
<body>
<div class="contenedor">
    <header class="cabecera">
        <div>
            <p class="eyebrow">Spring MVC · API Gateway · Microservicios</p>
            <h1>Supervisión de pedidos</h1>
            <p class="subtitulo">
                Revisión registrada por pedidos-service; listado y resumen calculados por pedidos-reportes-service.
            </p>
        </div>

        <div class="acciones-cabecera">
            <c:url var="pedidosUrl" value="/pedidos"/>
            <a href="${pedidosUrl}" class="boton-link boton-link-secundario">
                <span aria-hidden="true">←</span>
                Volver a pedidos
            </a>

            <c:url var="logoutUrl" value="/logout"/>
            <form method="post" action="${logoutUrl}">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button type="submit">Cerrar sesión</button>
            </form>
        </div>
        <div class="flujo">
            JSP → SupervisionPedidoController → RevisionClient → Gateway :18080 → pedidos-service / pedidos-reportes-service
        </div>
    </header>

    <c:if test="${not empty exito}">
        <div class="alerta exito"><c:out value="${exito}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alerta error"><c:out value="${error}"/></div>
    </c:if>

    <section class="tarjeta">
        <h2>Resumen de revisiones</h2>
        <div class="resumen-grid">
            <div class="indicador">
                <span class="indicador-valor"><c:out value="${resumen.totalPedidos}"/></span>
                <span class="indicador-etiqueta">Total pedidos</span>
            </div>
            <div class="indicador">
                <span class="indicador-valor"><c:out value="${resumen.totalRevisados}"/></span>
                <span class="indicador-etiqueta">Revisados</span>
            </div>
            <div class="indicador">
                <span class="indicador-valor"><c:out value="${resumen.totalPendientes}"/></span>
                <span class="indicador-etiqueta">Pendientes</span>
            </div>
            <div class="indicador">
                <span class="indicador-valor">
                    <fmt:formatNumber value="${resumen.porcentajeRevisado}"
                                      minFractionDigits="2" maxFractionDigits="2"/> %
                </span>
                <span class="indicador-etiqueta">Porcentaje revisado</span>
            </div>
        </div>
    </section>

    <section class="tarjeta">
        <div class="titulo-tabla titulo-tabla-acciones">
            <div>
                <h2>Pedidos</h2>
                <p>Un pedido pendiente se revisa una sola vez. Revisar no modifica el stock.</p>
            </div>

            <c:url var="supervisionUrl" value="/supervision/pedidos"/>
            <form method="get" action="${supervisionUrl}" class="filtro">
                <label>
                    Estado
                    <select name="estado">
                        <option value="" ${empty estado ? 'selected' : ''}>Todos</option>
                        <option value="PENDIENTE" ${estado eq 'PENDIENTE' ? 'selected' : ''}>Pendientes</option>
                        <option value="REVISADO" ${estado eq 'REVISADO' ? 'selected' : ''}>Revisados</option>
                    </select>
                </label>
                <button type="submit">Filtrar</button>
            </form>
        </div>

        <div class="tabla-scroll">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Estado</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Total</th>
                    <th>Observación</th>
                    <th>Fecha revisión</th>
                    <c:if test="${puedeRevisar}"><th>Acción</th></c:if>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${revisiones}">
                    <tr>
                        <td><c:out value="${r.pedidoId}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${r.revisado}">
                                    <span class="estado estado-revisado">Revisado</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="estado estado-pendiente">Pendiente</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${r.cliente}"/></td>
                        <td><c:out value="${r.productoCodigo}"/></td>
                        <td>
                            S/ <fmt:formatNumber value="${r.total}" minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td><c:out value="${r.observacion}" default="—"/></td>
                        <td><c:out value="${r.fechaRevision}" default="—"/></td>
                        <c:if test="${puedeRevisar}">
                            <td>
                                <c:if test="${not r.revisado}">
                                    <c:url var="revisarUrl" value="/supervision/pedidos/${r.pedidoId}/revisar"/>
                                    <form method="post" action="${revisarUrl}" class="form-revisar">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <input type="hidden" name="estado" value="${fn:escapeXml(estado)}">
                                        <input name="observacion"
                                               required
                                               maxlength="500"
                                               placeholder="Observación"
                                               aria-label="Observación del pedido ${r.pedidoId}"
                                               value="${pedidoConError eq r.pedidoId.toString() ? fn:escapeXml(observacionIngresada) : ''}">
                                        <button type="submit">Revisar</button>
                                    </form>
                                </c:if>
                            </td>
                        </c:if>
                    </tr>
                </c:forEach>

                <c:if test="${empty revisiones}">
                    <tr>
                        <td colspan="${puedeRevisar ? 8 : 7}" class="sin-datos">No hay pedidos para el filtro seleccionado.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>
