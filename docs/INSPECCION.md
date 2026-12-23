# Inspección del DOM

## Actualización del 23 de diciembre de 2026

En la ficha se observaron dos configuradores. El título usa `main [data-testid$='-configurator'] > h1` y el selector de talla puede quedar en otro contenedor. La inspección autenticada verificó la señal «Cerrar sesión», la notificación de alta y una fila con cantidad uno. La bolsa incluyó la marca dentro del nombre. El resumen general contenía «Comprar» y el checkout mostró «Confirma tu compra» en `/tienda/oneCheckout`. El alcance de esa inspección fue una bota. Los selectores vigentes se encuentran en [.env.example](../.env.example) y los Page Objects.

## Inspección pública inicial del 22 de diciembre de 2026

Las observaciones siguientes documentan el punto de partida y pueden haber sido sustituidas por la inspección posterior.


Método: navegación con navegador remoto y lectura del DOM / árbol accesible. No es una ejecución Selenium ni se presume certificación. No se usó una cuenta autenticada.

| Pantalla | Observación real | Selector aplicado / estado |
|---|---|---|
| Home | Campo Buscar por producto, categoría y más... | input[data-testid$='-header-search-input']; id dinámico ignorado |
| Home | Categorías | button[data-testid$='-header-button-category'] observado; flujo usa buscador |
| Home | Iniciar sesión, menú de cuenta | button[data-testid$='-header-menu-dropdown-button']; visible como invitado; verificar versión autenticada |
| Home | shopping cart, enlace /tienda/cart | a[aria-label='shopping cart'] |
| PLP botas hombre | heading Botas hombre; enlaces PDP con h3 de nombre y h4 marca | main h1, main a[href*='/tienda/pdp/'] + h3/h4 |
| PDP bota Timberland | Bota Greenstride Motion 6 de piel para hombre, código 1150141640 | main h1; producto utilizado solo para reconocer estructura, no como fixture fija |
| PDP | Radios de talla, 26 cm, 27 cm, etc. | input[type='radio'][name='size-picker']; interacción por label asociado |
| PDP | 27 cm quedó checked después de interacción | lectura de isSelected |
| PDP | Cantidad 1 y decremento deshabilitado | input[aria-label='cantidad'], button[aria-label='decrease'], button[aria-label='increase'] |
| PDP | Comprar ahora / Agregar a mi bolsa | [data-testid='buy-now-button'], [data-testid='add-to-bag-button']; jamás se pulsa Comprar ahora de PDP |
| PDP invitado | Clic en Agregar a mi bolsa después de talla; no se corroboró confirmación | No hay evidencia de alta; no se repitió ni se efectuó compra |
| Bolsa invitado | Mi bolsa, No hay artículos en la bolsa, Inicia sesión | main h1 y párrafo con texto exacto; no se verificó bolsa poblada |
| PLP término inexistente | zzqaaut20261222sinresultados devolvió heading con el término y lista de artículos (6463 mostrados) | no afirmar cero resultados; N01 comprueba ausencia de coincidencia literal en títulos visibles |

No observado: DOM positivo de sesión autenticada, confirmación de agregado exitoso, contenedor/nombre/cantidad de filas de bolsa poblada, CTA de esa bolsa y marcador de destino del checkout. No se asignaron valores ficticios. Configurar en Mac según VALIDACION_MAC.md.
También se inspeccionaron las otras cinco consultas de catálogo, con el mismo heading h1 y tarjetas h3/h4. No se abrieron sus fichas ni se confirmó stock/variantes.

| Consulta | Ejemplo observado (no hardcodeado) | Marca |
|---|---|---|
| mocasines hombre | Mocasín para hombre | FLEXI |
| perfume | Perfume Sauvage para hombre | DIOR |
| computadora lenovo | Laptop Touch 83RR00Q4LS 15.3 pulgadas WUXGA Intel core 3 Integradas 8 GB RAM 512 GB | LENOVO |
| pantalla sony | Pantalla Smart TV LCD de 55 pulgadas 4K Bravia 2 K-55S20M2 con Google TV | SONY |
| consola xbox | Consola fija xbox series s de 1 tb edición estándar | MICROSOFT XBOX |

Se observaron recomendaciones irrelevantes (cámara Sony, controles Xbox, kits de perfume); las reglas las descartan.  El catálogo puede variar por fecha, región, sesión, promociones y experimentos.
