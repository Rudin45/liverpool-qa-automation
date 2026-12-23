# Estrategia y matriz de pruebas

Prioridad P0 = función esencial/riesgo de compra, P1 = funcional/riesgo alto, P2 = deseable. Los casos automatizados están implementados, pero su resultado real requiere corrida Selenium; los casos manuales no se presentan como automatizados.

## Resultados al 23 de diciembre de 2026

| Grupo | Resultado | Evidencia |
|---|---|---|
| Unitarias | 15 aprobadas de 15 | [Surefire](evidence/unit-tests.txt) |
| Dry-run | 11 escenarios, 35 pasos vinculados | [Cucumber](evidence/cucumber-dry-run.txt) |
| CI · `b40278f` | Unitarias, dry-run y publicación del artefacto exitosos en Java 17 | [QA checks #51394041048](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51394041048) |
| CI · `8ecc593` | Ejecución completada con éxito | [QA checks #2](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51395660769) |
| @F02 | 6 de 6 aprobados en navegador | [Regresión final](evidence/ejecuciones.md) |
| @negative | 2 de 2 aprobados en navegador | N01 y N02 |
| @edge | 2 de 2 aprobados en navegador | E01 y E02 |
| @F01 | Pendiente de certificación integral | Cuatro intentos con error, quinto en pausa por OTP |

**@public · 8ecc593** — 10/10 escenarios y 30/30 pasos aprobados, cero errores. Duración total de Maven de 2 min 27 s. Los casos manuales y las guardas adicionales quedan fuera del conteo de once escenarios.

## Casos trazables

| ID | Tipo | Prioridad | Precondición y pasos | Resultado esperado | Implementación | Estado real |
|---|---|---|---|---|---|---|
| F01 | E2E funcional | P0 | Cuenta QA autenticada, bolsa vacía, 6 productos pertinentes: abrir cada PDP, configurar variante y agregar 1; revisar bolsa y avanzar | Exactamente 6 líneas con una unidad, cada título coincide; checkout pre-pago abierto, sin pedido enviado | @F01, bolsa y checkout por identidad y cantidad | Pendiente de certificación |
| F02.1 | Funcional | P1 | Buscar botas hombre, abrir PDP | Título corresponde a bota de hombre | @F02 BOTAS | Aprobado |
| F02.2 | Funcional | P1 | Buscar mocasines hombre, abrir PDP | Mocasín de hombre, no zapato genérico | @F02 MOCASINES | Aprobado |
| F02.3 | Funcional | P1 | Buscar perfume, abrir PDP | Perfume/fragancia, no gel o crema | @F02 PERFUME | Aprobado |
| F02.4 | Funcional | P1 | Buscar computadora Lenovo, abrir PDP | Computadora marca Lenovo, no accesorio | @F02 LENOVO | Aprobado |
| F02.5 | Funcional | P1 | Buscar pantalla Sony, abrir PDP | Pantalla Sony, no accesorio | @F02 SONY | Aprobado |
| F02.6 | Funcional | P1 | Buscar consola Xbox, abrir PDP | Consola Xbox, no control ni juego | @F02 XBOX | Aprobado |
| N01 | Negativo | P1 | Buscar cadena inexistente | Ningún título de PDP coincide con esa cadena; recomendaciones permitidas | @N01; no presupone cero artículos | Aprobado |
| N02 | Negativo | P1 | Sesión nueva de invitado, abrir bolsa | Mi bolsa muestra mensaje vacío | @N02 | Aprobado |
| E01 | Borde | P1 | Abrir PDP bota, cantidad inicial 1 | Disminuir deshabilitado, no se admite 0 | @E01 | Aprobado |
| E02 | Borde | P2 | PDP bota, aumentar y disminuir | 1→2→1 y control de mínimo deshabilitado | @E02 | Aprobado |
| N03 | Negativo | P1 | Cuenta QA, bota sin elegir talla; intentar agregar | No aumenta bolsa; mensaje claro o selección requerida | Manual pendiente de DOM de error | Sin certificación manual |
| N04 | Negativo | P1 | Sesión expirada al agregar | Solicita autenticación sin mutar bolsa inesperadamente | Manual, solo cuenta QA | Sin certificación manual |
| N05 | Negativo | P0 | Cuenta QA, producto sin stock | No se agrega SKU indisponible; aviso claro | Manual, requiere inventario | Sin certificación manual |
| E03 | Borde | P1 | Agregar dos veces el mismo SKU de prueba | Cantidad/reflejo coherente, sin duplicación inesperada | Manual, no se ejecuta en E2E | Sin certificación manual |
| E04 | Borde | P1 | Cambiar stock o precio entre PDP y bolsa | UI informa cambio y total consistente, precio no forzado | Manual, requiere entorno controlado | Sin certificación manual |
| E05 | Borde | P0 | Variantes agotadas frente a disponibles | Impide selección/alta agotada | Manual | Sin certificación manual |
| E06 | Borde | P1 | Recargar bolsa después de agregar en cuenta QA | Persistencia de las líneas y cantidades de prueba | Parcial automatizado en F01: navegación a bolsa cada alta; recarga explícita manual | Sin certificación manual |
| E07 | Borde | P1 | Seleccionar tienda/CP fuera de cobertura | Mensaje de entrega y bloqueo de ruta no disponible | Manual, no inventar domicilio | Sin certificación manual |
| N06 | Negativo | P0 | Configuración sin opt-in de mutación o sin selector corroborado | Preflight detiene antes de crear navegador o mutar | Guardas de código (ver unitarias/validación) | Control técnico |
| N07 | Negativo | P0 | CTA diferente a etiqueta autorizada | No se hace clic | Guarda en CartPage | Control técnico |

En N01 el sitio devolvió una lista de artículos aun con término inexistente en inspección pública. La expectativa es relevancia de coincidencias, no número cero. Una evaluación de precisión de recomendaciones requiere un criterio de negocio independiente.

## Riesgos

Escala de probabilidad (P) e impacto (I) de 1 a 3. Prioridad = P×I, estimación cualitativa para planear, no medición histórica.

| Riesgo | P | I | Nivel | Mitigación / respuesta |
|---|---:|---:|---:|---|
| Compra real accidental | 1 | 3 | 3 | Cuenta sin medios registrados, permisos desactivados por defecto, botón exacto del resumen y ruta comprobada. Nunca pulsar Finalizar compra. |
| Límite de solicitudes OTP | 3 | 3 | 9 | Restricción reportada. Pausar el login y no pedir más códigos hasta recuperar el acceso. |
| Incompatibilidad ChromeDriver | 2 | 3 | 6 | Revisar Chrome y PATH. Usar Selenium Manager con controlador compatible. Separar la advertencia CDP del error de inicio. |
| Clic interceptado o desplazamiento fuera de límites | 3 | 3 | 9 | Cerrar aviso, medir área visible, desplazar solo si hace falta, verificar estabilidad y elemento bajo el punto. Un clic nativo. Falta validación real del ajuste. |
| Distintas interfaces de talla | 3 | 2 | 6 | Admitir radio y desplegable. Comprobar selección y ambos avisos de opción pendiente antes del clic. |
| Variación del nombre comercial | 2 | 3 | 6 | Comparar código de URL y título normalizado, permitiendo la marca completa. Rechazar duplicados. |
| Identificador de fila cambia en checkout | 2 | 3 | 6 | Detener si las seis filas difieren en ID, nombre o cantidad. Solo se observó la persistencia con una bota. |
| Cuenta bloqueada / CAPTCHA | 3 | 3 | 9 | Autenticación manual legítima; ejecución serial; detener y reportar, no evadir |
| Variaciones del DOM y pruebas A/B | 3 | 3 | 9 | Acotar el título al configurador y revisar todas las secciones visibles de variantes. Validar selectores en el DOM antes de cambiar código |
| Stock/variantes agotados | 3 | 3 | 9 | Datos dinámicos por tipo y marca; no forzar producto; reportar bloqueo de datos |
| Bolsa de cuenta preexistente | 2 | 3 | 6 | Exigir bolsa vacía y verificar cada alta; no eliminar artículos ajenos |
| Duplicación por click/retry | 2 | 3 | 6 | Clic único; esperar confirmación y verificar filas/qty; detener frente a incertidumbre |
| Fuga de correo/credenciales/dirección | 2 | 3 | 6 | Sin credenciales en repo, .env ignorado, no capturas de sesión autenticada, revisar video |
| Cambios de precio/promoción | 3 | 2 | 6 | Sin importes codificados; validar artículos/cantidad; consistencia monetaria como caso manual |
| Marketplace/entrega regional | 3 | 2 | 6 | Señalar restricciones y detener si variante o entrega requiere datos no disponibles |
| Latencia de interfaz | 3 | 2 | 6 | Esperas explícitas 25s configurables; no sleeps; conservar diagnóstico |
| Dependencias incompatibles | 2 | 2 | 4 | Versiones fijadas, Selenium Manager, Java 17 y CI offline |
| Interpretar dry-run como PASS real | 2 | 3 | 6 | Reportes separados y etiquetados; exigir evidencia Selenium de ejecución |

## Criterios de entrada/salida

Entrada: Chrome y Java 17 listos, red permitida, cuenta QA autorizada, bolsa vacía, sin tarjetas guardadas, datos disponibles y selectores comprobados.
Salida: F01 ejecutado realmente hasta destino pre-pago; seis líneas verificadas, negativos/edge públicos ejecutados, incidencias reproducibles y riesgos abiertos identificados. Si falta algún criterio, declararlo como pendiente o no ejecutado. No se solicita pago, carga ni seguridad ofensiva sobre producción.
