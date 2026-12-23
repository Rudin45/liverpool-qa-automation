# Guion de presentación · Liverpool QA Automation

Duración estimada de seis minutos con pausas breves. Las indicaciones en cursiva son para la grabación. Usa extractos revisados y evita mostrar la cuenta, el archivo de configuración local, los códigos de acceso o el perfil del navegador.

## 0:00–0:45 · Objetivo y alcance

*Mostrar la tabla de resultados del README y abrir checkout.feature.*

Hola. Voy a presentar la automatización de una compra en Liverpool hasta el paso previo al pago. El reto consiste en localizar seis productos, agregar una unidad de cada uno y comprobar que los mismos artículos llegan al checkout. Hay un límite claro para la prueba. En cuanto verificamos la pantalla de confirmación y los productos, termina el recorrido. No se envía ningún pedido.

La regresión final en Chrome completó los diez escenarios públicos y los treinta pasos sin errores en dos minutos y veintisiete segundos. El escenario autenticado, F01, sigue pendiente de certificación. Voy a mostrar qué cubre cada resultado y cómo investigué los problemas encontrados al ejecutar la suite.

## 0:45–1:35 · Arquitectura

*Mostrar el árbol de paquetes. Seguir un paso desde catalog.feature hasta ShoppingSteps y CatalogPage.*

El proyecto usa Java con objetivo de compilación 17, Maven, Selenium 4, Cucumber y JUnit 5. Elegí Page Object Model para que cada pantalla tenga sus propias reglas de interacción. Por ejemplo, el paso de búsqueda indica la categoría. HomePage escribe la consulta y CatalogPage revisa las tarjetas antes de elegir un producto.

Las reglas de negocio están separadas del navegador. ProductSpec permite distinguir una computadora Lenovo de una mochila para laptop, o una consola Xbox de un control. Puedo probar esas decisiones con JUnit sin depender del inventario de la tienda. PicoContainer proporciona un contexto por escenario para compartir el navegador y los productos seleccionados sin conservar estado global entre pruebas.

## 1:35–2:25 · Qué demuestran las pruebas

*Mostrar los extractos de unitarias y dry-run, y después la tabla pública de ejecuciones.*

Las quince pruebas unitarias pasaron. Cubren clasificación, identidad de producto y restricciones para navegar al checkout. El dry-run resolvió once escenarios y treinta y cinco pasos. Esa comprobación detecta problemas de vinculación entre Gherkin y Java, pero no abre Chrome.

En navegador real se aprobaron las seis búsquedas de producto, dos casos negativos y dos casos de borde. Un ejemplo interesante es la búsqueda de un término inexistente. La tienda puede mostrar recomendaciones. Por eso comprobamos si algún título contiene realmente el término consultado. También verificamos que la bolsa de invitado esté vacía y que el control de cantidad respete el mínimo de una unidad al pasar de uno a dos y volver a uno.

## 2:25–3:25 · Problemas reales de interfaz

*Mostrar el selector de título, CookieConsentComponent y la configuración de variantes en ProductPage.*

La primera ejecución pública dejó dos problemas reproducibles. En la ficha de mocasines había un título de producto y otro promocional. El selector general encontraba ambos. Acoté la búsqueda al encabezado que depende directamente del configurador. En Xbox, el aviso de cookies interceptaba el clic. Separé su tratamiento en un componente que espera a que desaparezca y volví a localizar el enlace del producto. La regresión pública posterior aprobó las seis categorías.

Más adelante, una bota reveló que el título y el selector de talla pueden estar en contenedores diferentes. Conservé la unicidad del título y revisé todos los configuradores visibles para detectar opciones pendientes. La implementación reconoce tanto botones de radio como una lista desplegable. Así evitamos intentar agregar un producto cuando todavía falta elegir una variante.

## 3:25–4:25 · Identidad de producto y seguridad

*Mostrar ProductIdentityTest y CheckoutPolicyTest. Usar solo datos del catálogo.*

La bolsa introdujo otra diferencia. La ficha mostraba una bota vaquera y la bolsa intercalaba la marca California en el nombre. El código del producto seguía siendo el mismo. Por eso extraigo el código del enlace y verifico además que el título coincida o que la diferencia sea la marca esperada. Compruebo cantidad uno y rechazo códigos duplicados o artículos adicionales.

La autenticación es manual y el escenario comienza con una bolsa vacía. La política de navegación solo admite el botón Comprar del resumen de Mi bolsa. En una inspección con una bota se comprobó la ruta oneCheckout y el encabezado Confirma tu compra. Allí se conservó el identificador de fila. La automatización compara esos identificadores, nombres y cantidades. Queda pendiente validar esa correspondencia con los seis artículos a la vez.

## 4:25–5:30 · Diagnóstico del escenario integral

*Mostrar la bitácora de los cuatro intentos. Señalar la etapa exacta que alcanzó cada uno.*

En el primer intento, el framework esperaba el buscador antes de dar tiempo para iniciar sesión. Separé la apertura autenticada y habilité una espera de ciento ochenta segundos. El segundo intento superó el login, pero falló por la ambigüedad de los contenedores. A partir de ahí registré el avance y la duración por producto.

En el tercero se confirmó una bota en la bolsa y el clic de los mocasines fue interceptado. No se repitió el agregado. En el cuarto, Selenium rechazó el desplazamiento antes de llegar al clic. La última modificación comprueba primero si el botón está libre. Si hace falta, calcula la distancia y desplaza la página. Después exige una posición estable y un punto de interacción despejado. El clic sigue siendo nativo y único. Esta modificación pasó las comprobaciones locales y requiere una ejecución real.

## 5:30–6:10 · Reproducibilidad y cierre

*Mostrar automation.yml y cerrar con el estado de la matriz.*

En la [ejecución del commit inicial](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51394041048), GitHub Actions completó las pruebas unitarias y el dry-run con Java 17 y publicó los reportes de ambas comprobaciones. La [segunda ejecución](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51395660769) también terminó con éxito. Ambas se realizaron sin acceder a Liverpool. Los reportes de las sesiones reales se conservan localmente y la entrega contiene extractos revisados.

El límite de solicitudes de códigos de acceso obliga a pausar el flujo autenticado. Cuando se restablezca el acceso, el siguiente paso será confirmar que la bolsa esté vacía y verificar los seis artículos hasta el checkout. La certificación exige esa evidencia completa y detenerse antes de cualquier acción de pago. Gracias.
