# Verificación técnica · 23 de diciembre de 2026

Se ejecutaron localmente Maven 3.9.10 y Temurin 21.0.10 en macOS, con compilación configurada para Java 17. Los dos comandos se ejecutaron con dependencias en caché y sin acceder a Liverpool.

| Comando | Resultado observado |
|---|---|
| `mvn -o -B -Dtest='*Test' test` | [15 unitarias aprobadas](evidence/unit-tests.txt), incluidas cinco de CheckoutPolicy, cuatro de ProductSpec y seis de ProductIdentity |
| `mvn -o -B -Dtest=LiveSuite -Dcucumber.execution.dry-run=true test` | [11 escenarios y 35 pasos](evidence/cucumber-dry-run.txt) vinculados. Los métodos Selenium no se ejecutaron. |

La [bitácora pública](evidence/ejecuciones.md) presenta la regresión final de `@public` por escenario y los cuatro fallos de F01. El dry-run más reciente no sustituye los reportes de navegador.

## GitHub Actions

La [ejecución 51394041048 de QA checks](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51394041048) finalizó con éxito para el [commit `b40278f`](https://github.com/Rudin45/liverpool-qa-automation/commit/b40278fe60fa91ce4f4b4c5f9806ae4aa3fde061) en el [repositorio público](https://github.com/Rudin45/liverpool-qa-automation). Esta revisión contiene 36 archivos versionados.

El trabajo `verify` usó Ubuntu y Temurin 17. Pasaron las pruebas unitarias y el dry-run de Cucumber. GitHub Actions publicó el artefacto `offline-verification-not-live-results` con los resúmenes de Surefire y los reportes de Cucumber. La retención configurada es de siete días desde la ejecución.

La segunda ejecución, [QA checks #2](https://github.com/Rudin45/liverpool-qa-automation/actions/runs/51395660769), finalizó con éxito para `8ecc593` (estado `completed`, conclusión `success`).

La CI mantiene desactivados el acceso al sitio, la modificación de la bolsa y la navegación al checkout. **@F01 sigue pendiente de certificación integral.**

## Límites de la evidencia

- Se inspeccionó el checkout con una bota. Queda pendiente comprobar seis líneas simultáneas al llegar al destino.
- El cuarto intento falló antes del clic. La comprobación posterior de bolsa no concluyó. El límite de OTP impide continuar.
- La nueva estrategia de desplazamiento compiló y pasó la validación local. Falta probarla contra la interfaz. La batería de unitarias cubre el modelo y las protecciones, no el desplazamiento de Selenium.

## Custodia

Los extractos de esta carpeta omiten rutas de usuario, información de sesión y trazas completas. Los originales permanecen en el directorio local excluido `evidencias-locales.*`, indexados por grupo e intento. En Surefire, tomar el archivo de LiveSuite para la ejecución Cucumber correspondiente. Los resultados unitarios antiguos que acompañan algunas copias son residuales y no deben sumarse.
