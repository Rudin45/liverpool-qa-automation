# Verificación técnica · 23 de diciembre de 2026

Se ejecutaron localmente Maven 3.9.10 y Temurin 21.0.10 en macOS, con compilación configurada para Java 17. Los dos comandos se ejecutaron con dependencias en caché y sin acceder a Liverpool.

| Comando | Resultado observado |
|---|---|
| `mvn -o -B -Dtest='*Test' test` | [15 unitarias aprobadas](evidence/unit-tests.txt), incluidas cinco de CheckoutPolicy, cuatro de ProductSpec y seis de ProductIdentity |
| `mvn -o -B -Dtest=LiveSuite -Dcucumber.execution.dry-run=true test` | [11 escenarios y 35 pasos](evidence/cucumber-dry-run.txt) vinculados. Los métodos Selenium no se ejecutaron. |

La [bitácora pública](evidence/ejecuciones.md) presenta los resultados históricos por escenario y los cuatro fallos de F01. El dry-run más reciente no sustituye los reportes de navegador.

## Límites de la evidencia

- GitHub Actions está configurado con JDK 17. Falta confirmar una corrida remota.
- Se inspeccionó el checkout con una bota. Queda pendiente comprobar seis líneas simultáneas al llegar al destino.
- El cuarto intento falló antes del clic. La comprobación posterior de bolsa no concluyó. El límite de OTP impide continuar.
- La nueva estrategia de desplazamiento compiló y pasó la validación local. Falta probarla contra la interfaz. La batería de unitarias cubre el modelo y las protecciones, no el desplazamiento de Selenium.

## Custodia

Los extractos de esta carpeta omiten rutas de usuario, información de sesión y trazas completas. Los originales permanecen en el directorio local excluido `evidencias-locales.*`, indexados por grupo e intento. En Surefire, tomar el archivo de LiveSuite para la ejecución Cucumber correspondiente. Los resultados unitarios antiguos que acompañan algunas copias son residuales y no deben sumarse.
