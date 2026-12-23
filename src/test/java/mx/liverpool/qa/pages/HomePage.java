package mx.liverpool.qa.pages;

import mx.liverpool.qa.config.Settings;
import java.util.List;
import mx.liverpool.qa.model.ProductSpec;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage extends BasePage {
    // DOM observado el 22-dic-2026.
    private static final By SEARCH = By.cssSelector("input[data-testid$='-header-search-input']");
    private static final By ACCOUNT = By.cssSelector("button[data-testid$='-header-menu-dropdown-button']");
    private static final By LOGOUT = By.cssSelector("button[data-testid$='-header-menu-dropdown-button-logout'] span");
    private static final By BAG = By.cssSelector("a[aria-label='shopping cart']");
    public HomePage(WebDriver driver) { super(driver); }
    public void open() {
        driver.get(Settings.HOME);
        awaitSearch();
    }
    public void openForAuthentication() {
        if (Settings.enabled("HEADLESS")) throw new IllegalStateException("Login interactivo requiere Chrome visible.");
        driver.get(Settings.HOME);
        System.out.println("Inicia sesión manualmente y vuelve al inicio de Liverpool.");
        WebDriverWait login = new WebDriverWait(driver, Settings.loginTimeout());
        login.ignoring(StaleElementReferenceException.class);
        verifyAccount(login);
        awaitSearch();
    }
    public void assertAuthenticated() { verifyAccount(wait); }

    private void rejectBlockedPage() {
        if (driver.getTitle().strip().equalsIgnoreCase("Access Denied") ||
                Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript("""
                    return /^\\s*Access Denied\\b/i.test(document.body?.innerText || "");
                    """))) {
            throw new IllegalStateException("Access Denied: Liverpool bloqueó el acceso. Ejecución detenida.");
        }
    }

    private void awaitSearch() {
        await("Página de inicio incompleta: falta el buscador visible", d -> {
            rejectBlockedPage();
            List<WebElement> inputs = visible(SEARCH);
            if (inputs.size() > 1) throw new IllegalStateException("Selector ambiguo: " + SEARCH);
            return inputs.size() == 1;
        });
    }

    // Señales HTML estándar para diagnóstico. No se leen valores ni se envía el formulario.
    private boolean hasLoginForm() {
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript("""
            return Array.from(document.forms).some(form =>
                Array.from(form.elements).some(field =>
                    field.getClientRects().length > 0 &&
                    (field.type === "password" ||
                     ["username", "current-password", "one-time-code"].includes(field.autocomplete))));
            """));
    }

    private void verifyAccount(WebDriverWait timeout) {
        String label = Settings.required("LIVERPOOL_ACCOUNT_LABEL");
        if (!"Cerrar sesión".equals(label)) throw new IllegalArgumentException("Se requiere el indicador Cerrar sesión");
        class LoginStatus {
            String state = "Página incompleta o en transición";
            boolean check(WebDriver d) {
                rejectBlockedPage();
                if (hasLoginForm()) {
                    state = "Formulario de autenticación visible";
                    return false;
                }
                state = "Página incompleta o en transición";
                if (!d.getCurrentUrl().startsWith(Settings.HOME)) return false;
                List<WebElement> buttons = visible(ACCOUNT);
                if (buttons.size() != 1) return false;
                String value = ProductSpec.normalize(text(buttons.get(0)));
                if (value.isBlank()) return false;
                state = "Inicio visible sin confirmación de sesión";
                if (value.contains("iniciar sesion")) return false;
                return d.findElements(LOGOUT).stream()
                    .filter(e -> label.equals(e.getDomProperty("textContent").trim())).count() == 1;
            }
        }
        LoginStatus status = new LoginStatus();
        timeout.withMessage(() -> "Sesión sin confirmar. " + status.state).until(status::check);
    }
    public void search(String query) {
        WebElement field = clickable(SEARCH);
        field.clear();
        field.sendKeys(query);
        field.sendKeys(Keys.ENTER);
    }
    public void openBag() { clickable(BAG).click(); }
}
