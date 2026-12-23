# Estado de la entrega

- [x] Documentar configuración segura, alcance, versiones y ejecución reproducible.
- [x] Separar evidencia de unitarias, dry-run, navegador público e intentos de F01.
- [x] Preparar CI con Java 17 para pruebas sin tráfico a Liverpool.
- [ ] Tras restablecer el acceso, comprobar la bolsa y certificar F01 con autorización. Hasta entonces, mantener el estado pendiente.
- [x] Confirmar la visibilidad del [repositorio público](https://github.com/Rudin45/liverpool-qa-automation) y los 36 archivos del [commit inicial `b40278f`](https://github.com/Rudin45/liverpool-qa-automation/commit/b40278fe60fa91ce4f4b4c5f9806ae4aa3fde061).
- [ ] En cada actualización, revisar `git status --short --ignored`, `git diff --cached --stat` y `git diff --cached` antes de confirmar cambios. Los patrones de exclusión no protegen archivos previamente versionados.
- [x] Confirmar el éxito de [QA checks #51394041048](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51394041048), incluidas las unitarias, el dry-run y la publicación del artefacto.
- [x] Verificar [QA checks #2](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51395660769) y la [regresión final en Chrome](evidence/ejecuciones.md) de `8ecc593`.
- [ ] Grabar el [video](GUION_VIDEO.md), comprobar audio y duración, y revisar cada pantalla antes de compartir enlaces.

La documentación puede presentarse como entrega parcial. La certificación de extremo a extremo exige seis productos y cantidades confirmados en bolsa y checkout, sin generar pedidos.
