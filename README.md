# Liverpool · Automatización de pruebas de compra

Evaluación técnica de QA para buscar seis productos, validar una unidad de cada uno en la bolsa y comprobar su permanencia al entrar al checkout. El recorrido termina antes del pago.

**Estado al 23 de diciembre de 2026.** **@public · 8ecc593** — 10/10 escenarios y 30/30 pasos aprobados, cero errores. Duración total de Maven de 2 min 27 s. **@F01 pendiente de certificación integral** tras cuatro intentos con error. El límite de OTP impide continuar la autenticación. La última estrategia de desplazamiento aún requiere validación real. La última consulta de bolsa no fue concluyente.

| Evidencia | Resultado | Alcance |
|---|---|---|
| [GitHub Actions · QA checks #51394041048](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51394041048) | Éxito en [`b40278f`](https://github.com/Rudin45/liverpool-qa-automation/commit/b40278fe60fa91ce4f4b4c5f9806ae4aa3fde061) | Unitarias, dry-run y publicación del artefacto en Java 17 |
| [QA checks #2](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51395660769) | Éxito en `8ecc593` | Unitarias y dry-run con Java 17 |
| [JUnit Jupiter](docs/evidence/unit-tests.txt) | 15/15 | Política de checkout, identidad y clasificación |
| [Cucumber dry-run](docs/evidence/cucumber-dry-run.txt) | 11 escenarios, 35 pasos vinculados | Sin navegador |
| [Ejecuciones reales](docs/evidence/ejecuciones.md) | 6 funcionales, 2 negativas y 2 de borde aprobadas | Chrome visible en `8ecc593` |
| @F01 | 0 de 4 intentos completados | Sin validación integral de los seis artículos |

## Arquitectura

El código está en `src/test/java/mx/liverpool/qa`. Los casos Gherkin residen en [catalog.feature](src/test/resources/features/catalog.feature) y [checkout.feature](src/test/resources/features/checkout.feature).

| Capa | Responsabilidad |
|---|---|
| `runner/LiveSuite` | JUnit Platform ejecuta Cucumber y genera reportes. |
| `hooks`, `driver`, `config` | PicoContainer crea un contexto por escenario. Hooks comprueba permisos, inicia Chrome y cierra el driver. Settings lee propiedades JVM antes que variables de entorno. |
| `steps/ShoppingSteps` | Orquesta los pasos y registra categoría, código, etapa y tiempo por producto en F01. |
| `pages` | Page Object Model. BasePage centraliza esperas explícitas. HomePage gestiona sesión y búsqueda. CatalogPage selecciona una ficha. ProductPage configura variantes y agrega. CartPage comprueba bolsa y destino. CookieConsentComponent gestiona el aviso. |
| `model`, `unit` | ProductSpec filtra resultados, SelectedProduct guarda la selección, ProductIdentity compara códigos y nombres y CheckoutPolicy restringe la navegación. |

Cada alta requiere confirmación positiva y revisión de la bolsa completa. Se comprueba el código del enlace, la compatibilidad del nombre con la marca, la cantidad y la ausencia de duplicados. En checkout se comparan identificadores de fila, nombres y cantidades con la bolsa porque las fichas ya no están enlazadas. Esta correspondencia se observó con una bota y falta probarla con seis artículos.

## Instalación y comprobación local

Instala JDK 17 y Maven 3.9.x, configura `JAVA_HOME` y añade Maven al PATH. Desde la raíz del proyecto verifica el JDK de Maven. La primera compilación descarga las dependencias del [pom.xml](pom.xml). Chrome y un driver compatible solo son necesarios para las ejecuciones reales.

```bash
java -version
mvn -version
mvn -B -Dtest='*Test' test
mvn -B -Dtest=LiveSuite -Dcucumber.execution.dry-run=true test
```

Versiones del proyecto: Java release 17, Selenium 4.27.0, Cucumber 7.20.1 con PicoContainer, JUnit Jupiter 5.11.4, JUnit Platform 1.11.4 y Surefire 3.5.2. Para repetir sin red con la caché completa, añade `-o` a Maven.

## Configuración local

En Bash o Zsh crea la configuración solo si no existe. Maven no carga el archivo automáticamente.

```bash
test -e .env || cp .env.example .env
chmod 600 .env
source .env
```

| Variables | Uso |
|---|---|
| `RUN_LIVE`, `HEADLESS`, `EVIDENCE_SCREENSHOTS` | Desactivadas por defecto. Las capturas de fallos solo se permiten en escenarios públicos. |
| `WAIT_SECONDS`, `LOGIN_WAIT_SECONDS` | 25 segundos para la interfaz y 180 para el acceso manual. |
| `LIVERPOOL_ACCOUNT_LABEL` | Texto fijo «Cerrar sesión» del menú. Nunca escribir el nombre del usuario. |
| `ALLOW_CART_MUTATION`, `ALLOW_CHECKOUT_NAVIGATION` | Permisos independientes, desactivados por defecto. Activarlos solo para un proceso autorizado. |
| `ADD_CONFIRM_CSS` | Indicador de éxito que debe aparecer después del clic. |
| `CART_ITEM_CSS`, `CART_ITEM_NAME_CSS`, `CART_ITEM_QUANTITY_CSS` | Fila global y selectores relativos de nombre y cantidad. |
| `CART_CHECKOUT_CSS`, `CART_CHECKOUT_LABEL`, `CHECKOUT_DESTINATION_CSS` | Resumen de la bolsa, botón «Comprar» y contenedor verificado de destino. CartPage exige coincidencia con la configuración inspeccionada. |

[.env.example](.env.example) contiene selectores observados y valores desactivados. No guardes claves, cookies, códigos OTP ni datos de cuenta. Revisa cualquier cambio del DOM antes de ajustar estos valores.

## Ejecuciones reales autorizadas

Los siguientes comandos de macOS usan Chrome visible. Se resuelve Maven antes de limitar el PATH del proceso para evitar un ChromeDriver incompatible instalado globalmente. Selenium Manager debe poder resolver el controlador compatible. Consulta la [guía de Mac](docs/VALIDACION_MAC.md).

```bash
env PATH="/usr/bin:/bin:/usr/sbin:/sbin" RUN_LIVE=true HEADLESS=false "$(command -v mvn)" -B -Dtest=LiveSuite -Dcucumber.filter.tags="@F02" test
```

Archiva los reportes antes de lanzar el siguiente grupo.

```bash
env PATH="/usr/bin:/bin:/usr/sbin:/sbin" RUN_LIVE=true HEADLESS=false "$(command -v mvn)" -B -Dtest=LiveSuite '-Dcucumber.filter.tags=@negative or @edge' test
```

### @F01 · Procedimiento condicionado

**En pausa por límite de OTP.** No solicitar más códigos mientras dure la restricción. El siguiente comando modifica una bolsa real. Solo procede después de recuperar el acceso, confirmar autorización, bolsa vacía y cuenta de prueba sin medios de pago. Requiere haber cargado `.env`.

```bash
env PATH="/usr/bin:/bin:/usr/sbin:/sbin" RUN_LIVE=true HEADLESS=false \
  ALLOW_CART_MUTATION=true ALLOW_CHECKOUT_NAVIGATION=true \
  "$(command -v mvn)" -B -Dtest=LiveSuite -Dcucumber.filter.tags="@F01" test
```

Inicia sesión manualmente en la ventana nueva y vuelve al inicio. Ante bloqueo o CAPTCHA, detén la prueba y documenta el impedimento sin intentar evadirlo. El único botón permitido para salir de «Mi bolsa» es «Comprar» dentro del resumen. Se exige la ruta exacta `/tienda/oneCheckout`, el contenedor `one-checkout-page-page` y «Confirma tu compra». Nunca seleccionar un método de pago ni pulsar «Finalizar compra». Tras cualquier resultado revisa la bolsa y retira exclusivamente altas de prueba comprobadas. El cierre del navegador no vacía la bolsa.

## Reportes e integración continua

Cucumber sobrescribe `target/cucumber.html`, `target/cucumber.json` y `target/cucumber.xml`. Surefire escribe en `target/surefire-reports/`. Abre el HTML localmente. Conserva una copia por corrida antes de otro comando o de limpiar Maven.

```bash
dest=$(mktemp -d evidencias-locales.XXXXXX) && cp -R target/cucumber.* target/surefire-reports "$dest/"
```

Los reportes originales pueden incluir rutas personales y detalles del navegador. Publica solo extractos revisados. [QA checks](.github/workflows/automation.yml) usa Temurin 17 en Ubuntu para unitarias y dry-run en push, pull request o ejecución manual. No requiere sesión ni abre Liverpool. El workflow conserva el artefacto técnico durante siete días. Consulta el [detalle de la ejecución verificada](docs/VERIFICACION_LOCAL.md#github-actions).

[Casos y riesgos](docs/CASOS_Y_RIESGOS.md) · [Verificación](docs/VERIFICACION_LOCAL.md) · [Guion de video](docs/GUION_VIDEO.md) · [Entrega](docs/ENTREGA.md)
