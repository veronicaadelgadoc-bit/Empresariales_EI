# Sistema de Pedidos · Revisión distribuida de pedidos (EI · NRC 4622)

> **Curso:** Desarrollo de Aplicaciones Empresariales Avanzado · ISIL · 2026-20
> **Rama evaluada:** `feature/ei-grupo-03` · **Hash inicial:** `7afd39db3d6835da0908695cce7c2b10cf4efc2a` · **Hash final:** `b7e531faaeeb4a1ee30e91fff63d7f49fed1519b` (código/pruebas)
> **Video:** https://www.youtube.com/watch?v=oVHdAKGm_fc

Evolución del Sistema de Pedidos hacia una solución de microservicios que **supervisa y revisa pedidos** conservando la trazabilidad local, con contratos REST, interoperabilidad **Spring Boot ↔ Jakarta EE**, **Eureka**, **API Gateway**, **Actuator**, clientes HTTP (`RestClient`) y pruebas reproducibles (Postman + JUnit).

---

## 1. Proyectos y puertos

| Proyecto | Tecnología | Puerto / context path | Eureka | Datos |
|---|---|---|---|---|
| `discovery-server` | Spring Cloud Netflix Eureka Server | 8761 | servidor | — |
| `api-gateway` | Spring Cloud Gateway Server WebMVC | 18080 | sí | — |
| `inventario-service` | Jakarta EE 10 · WildFly | 8082 · `/inventario-service` | no | SQL Server `InventarioDB` (propietario) |
| `pedidos-service` | Spring Boot 4.1.1 REST | 8085 | sí | MySQL `pedidosdb`: `pedido`, `pedido_revision` (propietario) |
| `pedidos-reportes-service` | Spring Boot 4.1.1 REST | 8083 · `/pedidos-reportes-service` | sí | Lectura JDBC de `pedido` (deuda documentada); revisiones **por HTTP** |
| `pedidos-web-client` | Spring MVC + JSP + Security | 8081 · `/sistema-pedidos` | no | No accede a bases de datos |

## 2. Arquitectura final

```
                 Navegador (JSP, sesión, roles, CSRF)          Postman / Runner
                              │                                       │
                              ▼                                       │
                   pedidos-web-client :8081 ──────────────┐           │
                                                          ▼           ▼
                                               ┌──────────────────────────┐
                                               │   api-gateway :18080     │──registro──┐
                                               └──────────────────────────┘            │
     GET /api/v1/pedidos, POST /api/v1/pedidos │ POST /api/v1/pedidos/{id}/revisiones   │
                         lb://pedidos-service  │                                        ▼
                                               ▼                          ┌──────────────────────┐
      ┌────────────────────────────── pedidos-service :8085 ──────────────│ discovery-server     │
      │  POST reserva (HTTP directo,  │  GET /api/v1/pedidos/revisiones   │ Eureka :8761         │
      │  URL/timeout configurables)   │  (interno, no publicado)          └──────────────────────┘
      ▼                               ▲                                            ▲
 inventario-service :8082             │ RestClient + LoadBalancerClient            │
 (Jakarta/WildFly)                    │                                            │
      │                     pedidos-reportes-service :8083 ────────registro────────┘
      ▼                     GET /api/v1/reportes/revisiones  → rewrite → /pedidos-reportes-service/api/v1/pedidos/revisiones
 SQL Server InventarioDB    GET /api/v1/reportes/estadisticas/revisiones → .../api/v1/pedidos/estadisticas/revisiones
                                     │
 MySQL pedidosdb  ◄── escribe ── pedidos-service      ◄── lectura histórica JDBC (solo tabla pedido) ── reportes
```

**Propiedad de datos:** Pedidos es dueño de `pedido` y `pedido_revision`; Inventario es dueño del stock en SQL Server. Reportes **no** lee `pedido_revision`: consume la API de Pedidos.

## 3. Requisitos y versiones

| Herramienta | Versión |
|---|---|
| Java | 21 |
| Maven | 3.9+ (o `mvnw` incluido) |
| Spring Boot | 4.1.1 · Spring Cloud 2025.1.5 (según POM de cada ZIP) |
| WildFly | según material de clase (Jakarta EE 10) |
| MySQL | 8.x (`pedidosdb`) |
| SQL Server | 2019+ (`InventarioDB`) |
| Postman | 10+ (Collection Runner) |

## 4. Bases de datos (scripts)

**MySQL** (`pedidos-service/database/`):

| Orden | Script | Propósito |
|---|---|---|
| 1 | `01_crear_pedidosdb.sql` | Base `pedidosdb` y tabla `pedido` (idempotente) |
| 2 | `02_migracion_revision_pedidos.sql` | **Migración EI:** `pedido.revisado BOOLEAN NOT NULL DEFAULT FALSE` y `pedido_revision` (`pedido_id` UNIQUE + FK). Idempotente |
| 3 | `03_usuarios_y_permisos.sql` | Usuarios de mínimo privilegio (reemplazar `<PASSWORD_...>`) |
| — | `04_reset_revisiones_demo.sql` | Deja todos los pedidos pendientes (repetir demo) |
| — | `05_consultas_verificacion.sql` | Consultas de evidencia C1–C3 y consistencia bandera/fila |

**SQL Server** (`inventario-service/database/`): `01_crear_inventario.sql`, `02_reset_stock_demo.sql`, `03_agregar_precio_catalogo.sql`.

## 5. Variables de entorno

No se versionan secretos. Los valores por defecto de los `application.properties` son de laboratorio; en cada equipo se recomienda exportar las variables.

| Servicio | Variable | Por defecto |
|---|---|---|
| todos (Eureka) | `EUREKA_URL` | `http://localhost:8761/eureka/` |
| pedidos-service | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | `jdbc:mysql://localhost:3306/pedidosdb...`, `spedidos_app` |
| pedidos-service | `INVENTARIO_URL` | `http://localhost:8082/inventario-service/api/inventario` |
| pedidos-reportes-service | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | `spedidos_reportes` (solo SELECT sobre `pedido`) |
| pedidos-reportes-service | `PEDIDOS_LOAD_BALANCED` | `true` (Eureka + LoadBalancer) |
| pedidos-reportes-service | `PEDIDOS_SERVICE_ID` / `PEDIDOS_URL` | `pedidos-service` / `http://localhost:8085` (si `LOAD_BALANCED=false`) |
| pedidos-reportes-service | `PEDIDOS_CONNECT_TIMEOUT_MS` / `PEDIDOS_READ_TIMEOUT_MS` | 2000 / 3000 |
| api-gateway | `INVENTARIO_ORIGIN`, `GATEWAY_CONNECT_TIMEOUT`, `GATEWAY_READ_TIMEOUT` | `http://localhost:8082`, 2s, 5s |
| pedidos-web-client | `GATEWAY_URL` | `http://localhost:18080` |
| pedidos-web-client | `PEDIDOS_OPERADOR_PASSWORD`, `PEDIDOS_CONSULTA_PASSWORD` | contraseñas de laboratorio |

Ejemplo (PowerShell): `$env:DB_PASSWORD="..."; .\mvnw spring-boot:run`

## 6. Orden de arranque

1. **MySQL** y **SQL Server** (ejecutar scripts de la sección 4).
2. **inventario-service** en WildFly (`mvn clean package` → desplegar WAR) y **discovery-server** (`mvn spring-boot:run`).
3. **pedidos-service** y **pedidos-reportes-service**.
4. **api-gateway** (18080).
5. **pedidos-web-client** → `http://localhost:8081/sistema-pedidos` (usuarios `operador` / `consulta`).

Verificar antes de probar: `http://localhost:8761` (GATEWAY, PEDIDOS-SERVICE y PEDIDOS-REPORTES-SERVICE en **UP**) y `GET /actuator/health` de las cinco aplicaciones Spring.

## 7. Rutas

### 7.1 Públicas (Gateway `http://localhost:18080`)

| Método | Ruta pública | Destino | Estado |
|---|---|---|---|
| GET, POST | `/api/v1/pedidos` | `lb://pedidos-service` | previa |
| **POST** | **`/api/v1/pedidos/{id}/revisiones`** | `lb://pedidos-service` | **nueva** |
| **GET** | **`/api/v1/reportes/revisiones?estado=`** | `lb://pedidos-reportes-service` → `/pedidos-reportes-service/api/v1/pedidos/revisiones` | **nueva** |
| **GET** | **`/api/v1/reportes/estadisticas/revisiones`** | → `/pedidos-reportes-service/api/v1/pedidos/estadisticas/revisiones` | **nueva** |
| GET | `/api/v1/reportes/**` | rewrite a `/pedidos-reportes-service/api/v1/pedidos/**` | previa |
| GET | `/api/v1/inventario/productos` | WildFly (sin Eureka) | previa |
| GET | `/api/v1/inventario/productos/codigo/{codigo}/stock` | WildFly | previa |

**No publicadas a propósito:** `GET /api/v1/pedidos/revisiones` (interna de Pedidos) y `POST .../reservas` de Inventario (solo la invoca Pedidos por HTTP directo).

### 7.2 Web (`http://localhost:8081/sistema-pedidos`)

| Método | Ruta | Roles | Nota |
|---|---|---|---|
| GET | `/supervision/pedidos?estado=` | OPERADOR, CONSULTA | Lista estado, cliente, producto, total, observación, fecha y resumen |
| POST | `/supervision/pedidos/{id}/revisar` | OPERADOR | CSRF obligatorio; llama al Gateway y aplica PRG |

## 8. Contratos y ejemplos JSON

**POST `/api/v1/pedidos/{id}/revisiones`** (público)

```http
POST http://localhost:18080/api/v1/pedidos/15/revisiones
Content-Type: application/json

{"observacion":"Conforme"}
```

```json
HTTP/1.1 201 Created
{"pedidoId":15,"revisado":true,"observacion":"Conforme","fechaRevision":"2026-12-16T10:30:00"}
```

| Código | Caso | Ejemplo de cuerpo (ProblemDetail) |
|---|---|---|
| 400 | observación vacía, ID no positivo/no numérico, JSON ausente | `{"title":"Solicitud inválida","status":400,"detail":"La observación es obligatoria."}` |
| 404 | ID inexistente | `{"title":"Pedido no encontrado","status":404,"detail":"No existe el pedido con ID 999999999."}` |
| 409 | ya revisado | `{"title":"Revisión duplicada","status":409,"detail":"El pedido 15 ya fue revisado; una revisión no puede repetirse."}` |

**GET `/api/v1/pedidos/revisiones?estado=REVISADO`** (interno de Pedidos) y **GET `/api/v1/reportes/revisiones?estado=REVISADO`** (público, misma estructura):

```json
[
  {"pedidoId":15,"cliente":"Ana Torres","productoCodigo":"TEC-001","total":120.00,
   "revisado":true,"observacion":"Conforme","fechaRevision":"2026-12-16T10:30:00"},
  {"pedidoId":14,"cliente":"Luis Rojas","productoCodigo":"MON-001","total":850.00,
   "revisado":false,"observacion":null,"fechaRevision":null}
]
```

`estado`: `PENDIENTE`, `REVISADO` o ausente (todos). Otro valor → **400**. Reportes responde **503** si Pedidos no está disponible.

**GET `/api/v1/reportes/estadisticas/revisiones`**

```json
{"totalPedidos":3,"totalRevisados":1,"totalPendientes":2,"porcentajeRevisado":33.33}
```

`porcentajeRevisado` = revisados / total × 100 (2 decimales, HALF_UP); `0` si no hay pedidos. Se calcula en el Service de Reportes a partir de la API de Pedidos sin filtro.

## 9. Diseño de la revisión transaccional (núcleo PA4)

`RevisionServiceImpl.revisar()` es `@Transactional` (transacción **local** de MySQL):

1. Valida ID positivo y observación no vacía (≤ 500) **antes** de tocar la base.
2. `UPDATE pedido SET revisado = TRUE WHERE id = ? AND revisado = FALSE` (actualización condicional).
3. 0 filas → `404` si no existe, `409` si ya estaba revisado.
4. `INSERT INTO pedido_revision (...)`. Si falla (p. ej. `uk_pedido_revision_pedido`), la excepción revierte el UPDATE.

**Concurrencia:** dos solicitudes simultáneas sobre el mismo pedido: InnoDB bloquea la fila en el UPDATE; la segunda re-evalúa `revisado = FALSE`, afecta 0 filas y recibe 409. La restricción `UNIQUE (pedido_id)` es la segunda barrera. Revisar **no** llama a Inventario ni modifica stock. Todo el SQL es parametrizado (`JdbcTemplate`).

## 10. Consistencia entre MySQL y SQL Server (riesgo documentado)

El registro de pedidos (sin cambios funcionales respecto a S15) hace: **(1)** `POST` de reserva a Jakarta → SQL Server confirma y descuenta stock; **(2)** `INSERT` del pedido en MySQL dentro de `@Transactional`.

- `@Transactional` **no revierte una llamada HTTP remota**: si (1) se confirma y (2) falla (MySQL caído, error de commit), queda **stock descontado sin pedido**.
- Ante un timeout no se sabe si la reserva se aplicó; por eso **no se repite automáticamente** el POST de reserva ni el de revisión (evita doble descuento o doble revisión). La API responde 503 indicando verificar stock/pedidos antes de reintentar.
- Mitigaciones fuera de alcance (solo análisis): patrón Saga con compensación (liberar reserva), Outbox, clave de idempotencia en la reserva, conciliación periódica stock vs. pedidos.
- La anulación de PA2 (devolución de stock) se reconoce como operación entre servicios sin atomicidad global; no se reimplementa.

## 11. Pruebas

### 11.1 JUnit (`mvn test` en los proyectos Spring modificados)

```bash
cd pedidos-service && ./mvnw test
cd ../pedidos-reportes-service && ./mvnw test
cd ../pedidos-web-client && ./mvnw test
```

| Proyecto | Clase | Qué demuestra |
|---|---|---|
| pedidos-service | `RevisionServiceIntegrationTest` | **Revisión válida con commit real** (H2, sin `@Transactional` en el test); **rollback real**: se siembra una fila previa para forzar fallo del INSERT después del UPDATE → bandera sigue en `false` y sin fila nueva (C6); duplicado; validaciones sin cambios parciales; filtros |
| pedidos-service | `RevisionApiControllerTest` | **Contrato HTTP con MockMvc**: 201, **409 duplicado**, **400 observación vacía**, 404, 400 ID inválido y estado inválido |
| pedidos-reportes-service | `RevisionReporteControllerTest` | Estadísticas (totales, 33.33 %, 0 sin pedidos), filtro, 400, **503** |
| pedidos-reportes-service | `PedidosRevisionRestClientTest` | `RestClient` contra servidor simulado (`MockRestServiceServer`): deserialización, 500→503, 400→400; resolución por LoadBalancer |
| pedidos-web-client | `SupervisionPedidoControllerTest` | PRG con flash, 409 comprensible, ID inválido, 503 |
| pedidos-web-client | `SupervisionSecurityIntegrationTest` | Anónimo → login; CONSULTA → 403; OPERADOR sin CSRF → 403 |

### 11.2 Postman (`postman/`)

1. Importar `EI_4622_Revision_Pedidos.postman_collection.json` y `EI_4622_Local.postman_environment.json`.
2. Seleccionar el entorno **EI 4622 Local** (`baseGateway=http://localhost:18080`).
3. **Runner** → carpeta *C1–C7 por Gateway* → ejecutar en orden → exportar resultados.

16 solicitudes automatizadas: stock antes/después, registro (×2), revisión válida, stock sin cambios, duplicado (409), observación vacía (400), ID inexistente (404), estado inválido (400), listados REVISADO/PENDIENTE/todos, resumen, reserva no publicada y health del Gateway. Cada ejecución crea clientes únicos (`Date.now()`), por lo que los datos son **reiniciables** sin limpiar la base. Si falta stock, ejecutar `02_reset_stock_demo.sql`. La carpeta *Diagnóstico directo* consulta health de Eureka, Pedidos y Reportes y el registro de Eureka (solo diagnóstico).

### 11.3 Matriz C1–C7

| Caso | Evidencia |
|---|---|
| C1 | Postman 00–03 + `05_consultas_verificacion.sql` (ID/total en MySQL) + stock en SQL Server antes/después |
| C2 | Postman 04, 05, 10 + JSP de supervisión + consulta de fila única |
| C3 | Postman 06 + consulta (observación y cantidad de filas sin cambio) |
| C4 | Postman 07, 08, 09 + consulta (sin cambios parciales) |
| C5 | Postman 10–13 (filtros, totales, porcentaje) |
| C6 | `RevisionServiceIntegrationTest.falloEnInsertRevierteElUpdate` |
| C7 | Dashboard Eureka, Postman 14–15 y carpeta de diagnóstico, health de las 5 apps |

## 12. Cambios por proyecto

| Proyecto | Cambios EI |
|---|---|
| pedidos-service | Paquete `revision` (repositorio JDBC, servicio `@Transactional`, excepciones, estado), `RevisionApiController`, DTO, `PedidoApiAdvice` (400/404/409), scripts SQL, pruebas, comentario de consistencia en `PedidoServiceImpl` |
| pedidos-reportes-service | `PedidosRevisionRestClient` + `PedidosUriResolver` (Eureka/LoadBalancer), `RevisionReporteService`, `RevisionReporteController`, 400/503 en `ApiExceptionHandler`, dependencia `spring-boot-starter-restclient`, pruebas |
| api-gateway | Ruta `pedidos-revision` (solo POST) y `reportes-revisiones`; rutas previas conservadas; timeouts por variable |
| pedidos-web-client | `RevisionRestClient`, `SupervisionPedidoController`, `supervision-pedidos.jsp`, reglas de seguridad, enlace desde `pedidos.jsp`, estilos, pruebas |
| discovery-server, inventario-service | Sin cambios de código (se reutilizan) |

**Origen PA4:** `Núcleo mínimo implementado en esta rama sobre los ZIP S15 del docente.`.

## 13. Limitaciones

- Sin transacción distribuida ni compensación automática entre MySQL y SQL Server (sección 10).
- Reportes conserva lecturas históricas de `pedido` vía JDBC (deuda técnica permitida); las revisiones sí se consumen por HTTP.
- `inventario-service` y `pedidos-web-client` no se registran en Eureka; el Gateway llega a WildFly por URL configurable.
- Las estadísticas de revisión traen la lista completa de Pedidos (sin paginación): adecuado para laboratorio, no para grandes volúmenes.
- Usuarios en memoria y contraseñas de laboratorio; sin OAuth/JWT, Docker, Kafka ni .NET (fuera de alcance).
- Solo datos de prueba.
