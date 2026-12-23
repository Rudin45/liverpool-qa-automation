# Bitácora de navegador · 22 y 23 de diciembre de 2026

**@public · 8ecc593** — 10/10 escenarios y 30/30 pasos aprobados, cero errores. Duración total de Maven de 2 min 27 s.

Chrome visible. Surefire registró 146.089 s para la suite. Los tiempos por escenario incluyen los hooks. F01 quedó excluido por etiqueta.

| Caso | Prueba | Resultado | Segundos |
|---|---|---|---:|
| F02.1 | Botas | Aprobado | 16.946 |
| F02.2 | Mocasines | Aprobado | 15.517 |
| F02.3 | Perfume | Aprobado | 16.377 |
| F02.4 | Computadora Lenovo | Aprobado | 14.275 |
| F02.5 | Pantalla Sony | Aprobado | 15.32 |
| F02.6 | Consola Xbox | Aprobado | 14.637 |
| N01 | Búsqueda sin coincidencia literal | Aprobado | 10.645 |
| N02 | Bolsa vacía de invitado | Aprobado | 11.368 |
| E01 | Cantidad mínima | Aprobado | 15.623 |
| E02 | Cantidad 1 → 2 → 1 | Aprobado | 15.061 |

## F01 · Pendiente de certificación integral

| Intento | Segundos | Última evidencia y error | Acción posterior |
|---|---:|---|---|
| 1 | 34.012 | Timeout al esperar el buscador antes del login. No se inició la espera manual. | Separar la apertura autenticada y esperar hasta 180 segundos. |
| 2 | 115.327 | Login y bolsa vacía aprobados. Varios elementos main visibles al configurar una unidad. Categoría no registrada. | Revisar los configuradores visibles y registrar el avance por categoría. |
| 3 | 138.334 | Bota 99987467803 confirmada en bolsa, 1 unidad, 14.468 s. Mocasín 1173282923 con clic interceptado, 11.925 s. No se identificó el elemento bloqueante. | En la revisión solo estaba la bota. Se retiró y se confirmó bolsa vacía. Se incorporó verificación del punto de interacción. |
| 4 | 78.490 | Bota 99987467803 configurada, 12.588 s. MoveTargetOutOfBoundsException en scrollToElement antes del clic. | Desplazamiento relativo condicional y alternativa de posicionamiento. Pendiente de prueba real. |

Los tiempos por producto incluyen las etapas alcanzadas de selección, configuración, alta y comprobación. Ningún intento automatizado alcanzó el checkout. La inspección manual con una bota es independiente. El límite de OTP se reportó después del cuarto intento. No hubo quinto intento ni certificación de la bolsa posterior.
