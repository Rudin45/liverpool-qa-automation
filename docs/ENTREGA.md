# Revisión previa a la publicación

- [x] Documentar configuración segura, alcance, versiones y ejecución reproducible.
- [x] Separar evidencia de unitarias, dry-run, navegador público e intentos de F01.
- [x] Preparar CI con Java 17 para pruebas sin tráfico a Liverpool.
- [ ] Tras restablecer el acceso, comprobar la bolsa y certificar F01 con autorización. Hasta entonces, mantener el estado pendiente.
- [ ] Revisar los archivos que se incluirán en el repositorio y los permisos de acceso. No incluir archivos de sesión, datos personales, configuración local, perfiles ni informes crudos.
- [ ] Tras autorizar la publicación, revisar `git status --short --ignored`, `git diff --cached --stat` y `git diff --cached` antes de confirmar cambios. Los patrones de exclusión no protegen archivos previamente versionados.
- [ ] Validar la ejecución remota de QA checks y la disponibilidad del resumen de resultados.
- [ ] Grabar el [video](GUION_VIDEO.md), comprobar audio y duración, y revisar cada pantalla antes de compartir enlaces.

La documentación puede presentarse como entrega parcial. La certificación de extremo a extremo exige seis productos y cantidades confirmados en bolsa y checkout, sin generar pedidos.
