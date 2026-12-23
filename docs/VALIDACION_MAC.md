# Ejecución controlada en macOS

1. Comprueba el JDK con `/usr/libexec/java_home -V`. Con JDK 17 instalado, usa `export JAVA_HOME=$(/usr/libexec/java_home -v 17)` y verifica `mvn -version`. Las últimas pruebas locales se ejecutaron con Temurin 21 y compilación release 17.
2. Sigue los [comandos y la configuración del README](../README.md). Ejecuta unitarias y dry-run antes de abrir Chrome. No uses la suite sin filtro en producción.
3. Si ChromeDriver falla al iniciar sesión de navegador, compara `chromedriver --version` y la versión de Chrome. En esta Mac el PATH global resolvía el controlador 140 para Chrome 159. El PATH reducido permitió usar la caché compatible de Selenium Manager. La advertencia de CDP 159 fue independiente del fallo de compatibilidad.
4. Para F01 comprueba primero las condiciones del README. Si hay límite OTP, suspende el acceso. Al reanudar con permiso, introduce las credenciales solo en Chrome. La aplicación comprueba el botón de cuenta y «Cerrar sesión» antes de exigir el buscador.
5. Si falla una operación, guarda la evidencia, identifica el último código confirmado y revisa la bolsa antes de repetir. Elimina solo la fila de prueba que coincida en código, variante y cantidad. Si hay dudas, conserva la fila para revisión. Confirma «No hay artículos en la bolsa» y ausencia de filas tras recargar.
6. Ante cambios de selectores, revisa el DOM sin extraer datos de sesión. Conserva las validaciones de identidad y compara los selectores con la plantilla pública y las restricciones de CartPage.
