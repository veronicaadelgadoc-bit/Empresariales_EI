# Guía de commits (entrega individual)

El repositorio entregado tiene:

- `main`: commit inicial con los seis ZIP del docente, sin modificar (es el **hash inicial**).
- `feature/ei-grupo-XX`: rama de trabajo con todos los cambios de la EI **sin confirmar**.

Para que el historial muestre el aporte de forma trazable (I1), confirma los cambios en **un commit por bloque**, con tu propia cuenta de GitHub. Renombra la rama con tu número de grupo: `git branch -m feature/ei-grupo-XX feature/ei-grupo-07`.

## 1. Configurar y publicar

```bash
git config user.name "Verónica Delgado"
git config user.email "06520691@mail.isil.pe"
git remote add origin https://github.com/veronicaadelgadoc-bit/<repo>.git
git push -u origin main
```

## 2. Commits por bloque (en este orden)

| N.º | Archivos | Mensaje |
|---|---|---|
| 1 | `pedidos-service/database` y `pedidos-service/src/main/java/com/isil/pe/revision/RevisionJdbcRepository.java`, `EstadoRevision.java`, `PedidoRevision.java` | `feat(pedidos): migración revisado/pedido_revision y repositorio JDBC` |
| 2 | resto de `pedidos-service/src/main` | `feat(pedidos): revisión @Transactional y contrato REST 201/400/404/409` |
| 3 | `pedidos-service/src/test` | `test(pedidos): commit real, rollback real y MockMvc` |
| 4 | `pedidos-reportes-service` | `feat(reportes): revisiones vía RestClient + LoadBalancer y estadísticas` |
| 5 | `api-gateway` | `feat(gateway): ruta POST de revisión y rutas de reportes` |
| 6 | `pedidos-web-client` | `feat(web): vista de supervisión con PRG, roles y CSRF` |
| 7 | `postman`, `README.md`, `docs`, `.gitignore` | `docs: README, colección Postman y guía` |

Ejemplo:

```bash
git add pedidos-service/database pedidos-service/src/main/java/com/isil/pe/revision/RevisionJdbcRepository.java pedidos-service/src/main/java/com/isil/pe/revision/EstadoRevision.java pedidos-service/src/main/java/com/isil/pe/revision/PedidoRevision.java
git commit -m "feat(pedidos): migración revisado/pedido_revision y repositorio JDBC"
```

Al terminar: `git push -u origin feature/ei-grupo-XX`. Copia cada hash (`git log --oneline`) en la sección 9 del informe.

## 3. Antes de entregar

- Anota el hash inicial y el final en el README y en el informe.
- Revisa que `target/` no esté versionado y que no haya contraseñas reales.
- Si el repositorio es privado, invita al docente y comprueba que tenga acceso.
