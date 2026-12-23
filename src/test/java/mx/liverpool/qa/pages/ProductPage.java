package mx.liverpool.qa.pages;

import mx.liverpool.qa.config.Settings;
import mx.liverpool.qa.model.*;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.MoveTargetOutOfBoundsException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ProductPage extends BasePage {
    private static final String CONFIGURATOR_CSS = "main [data-testid$='-configurator']";
    private static final By CONFIGURATORS = By.cssSelector(CONFIGURATOR_CSS);
    static final By TITLE = By.cssSelector(CONFIGURATOR_CSS + " > h1");
    private static final By ADD = By.cssSelector("[data-testid='add-to-bag-button']");
    private static final By BUY = By.cssSelector("[data-testid='buy-now-button']");
    private static final By SIZE = By.cssSelector("main input[type='radio'][name='size-picker']");
    private static final By SIZE_MENU = By.cssSelector("main button[data-testid='selection-button-simple-picker-undefined-button-selection']");
    private static final By SIZE_OPTION = By.cssSelector("button[data-testid^='selection-button-simple-picker-undefined-option-picker-sheet-simple-picker-btn-']");
    private static final By QUANTITY = By.cssSelector("main input[aria-label='cantidad']");
    private static final By DECREASE = By.cssSelector("main button[aria-label='decrease']");
    private static final By INCREASE = By.cssSelector("main button[aria-label='increase']");
    public ProductPage(WebDriver driver) { super(driver); }
    public void verify(SelectedProduct product) {
        assertEquals(ProductSpec.normalize(product.title()), ProductSpec.normalize(text(one(TITLE))));
        assertTrue(product.spec().matches(product.title(), product.brand()), "El producto debe corresponder a su categoría/marca");
        one(ADD); one(BUY);
    }
    public void configureOneUnit() {
        new CookieConsentComponent(driver).dismissIfPresent();
        one(QUANTITY);
        List<WebElement> options = driver.findElements(SIZE);
        if (!options.isEmpty()) {
            selectRadio(options);
        } else if (!visible(SIZE_MENU).isEmpty() && pending(text(one(SIZE_MENU)))) {
            selectFromMenu();
        }
        // El título y la talla pueden estar en configuradores visibles distintos.
        one(TITLE);
        List<WebElement> configurators = visible(CONFIGURATORS);
        assertFalse(configurators.isEmpty(), "No hay configurador visible");
        assertFalse(configurators.stream().anyMatch(c -> pending(text(c))),
            "Variante requerida sin resolver; inspeccionar PDP.");
        assertEquals("1", one(QUANTITY).getAttribute("value"), "Cantidad inicial debe ser 1");
    }
    private static boolean pending(String value) {
        return value.contains("Seleccione una opción") || value.contains("Selecciona una opción");
    }
    private static WebElement firstAvailable(List<WebElement> options) {
        return options.stream().filter(WebElement::isEnabled)
            .filter(e -> !"true".equals(e.getAttribute("aria-disabled"))).findFirst().orElse(null);
    }
    private void selectFromMenu() {
        clickable(SIZE_MENU).click();
        WebElement option = await("Talla disponible en el desplegable", d -> firstAvailable(visible(SIZE_OPTION)));
        String size = text(option);
        assertFalse(size.isBlank(), "Talla sin texto identificable");
        option.click();
        await("Talla confirmada en el selector", d -> {
            List<WebElement> menus = visible(SIZE_MENU);
            return menus.size() == 1 && text(menus.get(0)).lines().map(String::trim).anyMatch(size::equals);
        });
    }
    private void selectRadio(List<WebElement> options) {
        if (options.stream().noneMatch(WebElement::isSelected)) {
            WebElement option = firstAvailable(options);
            assertNotNull(option, "No hay una variante disponible.");
            String id = option.getAttribute("id");
            if (id == null || id.isBlank()) throw new IllegalStateException("Radio sin id asociado; inspeccionar variante.");
            // Se usa la relación label/for observada, no IDs de SKU fijos.
            By label = By.xpath("//main//label[@for=" + xpathLiteral(id) + "]");
            clickable(label).click();
            await("Variante seleccionada", d -> d.findElements(SIZE).stream().anyMatch(WebElement::isSelected));
        }
    }
    public void addOnce() {
        if (!Settings.enabled("ALLOW_CART_MUTATION")) throw new IllegalStateException("Se requiere ALLOW_CART_MUTATION=true.");
        By confirmation = By.cssSelector(Settings.required("ADD_CONFIRM_CSS"));
        CookieConsentComponent cookies = new CookieConsentComponent(driver);
        cookies.dismissIfPresent();
        positionAddButton();
        WebElement button = readyToAdd(cookies);
        assertTrue(visible(confirmation).isEmpty(), "La confirmación de alta ya era visible antes del clic; el selector no demuestra una nueva alta.");
        button.click(); // Único clic de alta, fuera de la espera.
        one(confirmation);
    }

    private record Measurement(String diagnostic, int deltaY) {}

    private Measurement measure(WebElement button) {
        // Usar el centro de la parte visible del primer rectángulo, como WebDriver.
        List<?> result = (List<?>) ((JavascriptExecutor) driver).executeScript("""
            const b = arguments[0], r = b.getClientRects()[0];
            if (!r) return ['Sin rectángulo visible', 0];
            const geometry = ' viewport=' + [innerWidth,innerHeight] +
                ' rect(x,y,w,h)=' + [r.x,r.y,r.width,r.height];
            const dy = Math.round(r.top + r.height/2 - innerHeight/2);
            const l = Math.max(0,r.left), t = Math.max(0,r.top);
            const right = Math.min(innerWidth,r.right), bottom = Math.min(innerHeight,r.bottom);
            if (right <= l || bottom <= t) return ['Fuera del área visible' + geometry, dy];
            const x = Math.floor((l+right)/2), y = Math.floor((t+bottom)/2);
            const hit = document.elementFromPoint(x,y);
            const details = geometry + ' punto=' + [x,y];
            if (hit && b.contains(hit)) return ['OK' + details, 0];
            if (!hit) return ['Sin elemento' + details, dy];
            const attr = key => (hit.getAttribute(key) || '').replace(/[^a-zA-Z0-9_-]/g,'').slice(0,80);
            return ['Obstrucción' + details + ' tag=' + hit.tagName +
                ' data-testid=' + attr('data-testid') + ' role=' + attr('role') +
                ' position=' + getComputedStyle(hit).position, dy];
            """, button);
        return new Measurement((String) result.get(0), ((Number) result.get(1)).intValue());
    }

    private void positionAddButton() {
        Measurement initial = measure(clickable(ADD));
        System.out.println("Agregar: " + initial.diagnostic() + " deltaY=" + initial.deltaY());
        if (initial.deltaY() == 0) return;
        try {
            new Actions(driver).scrollByAmount(0, initial.deltaY()).perform();
        } catch (MoveTargetOutOfBoundsException outside) {
            System.out.println("Desplazamiento fuera de límites. Centrando con scrollIntoView.");
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest', behavior:'instant'});",
                clickable(ADD));
        }
    }

    private WebElement readyToAdd(CookieConsentComponent cookies) {
        class Target {
            WebElement previous;
            String position;
            String obstruction;

            WebElement inspect(WebDriver d) {
                if (cookies.dismissIfPresent()) previous = null;
                List<WebElement> buttons = visible(ADD);
                if (buttons.size() > 1) throw new IllegalStateException("Selector ambiguo: " + ADD);
                if (buttons.isEmpty() || !buttons.get(0).isEnabled()) {
                    previous = null;
                    return null;
                }
                WebElement button = buttons.get(0);
                String sample = measure(button).diagnostic();
                if (!sample.startsWith("OK ")) {
                    if (!sample.equals(obstruction)) System.out.println(sample);
                    obstruction = sample;
                    previous = null;
                    return null;
                }
                boolean stable = button.equals(previous) && sample.equals(position);
                previous = button;
                position = sample;
                if (stable) System.out.println("Agregar estable: " + sample);
                return stable ? button : null;
            }
        }
        Target target = new Target();
        return wait.withMessage(() -> "Agregar requiere un botón estable y libre de obstrucciones"
            + (target.obstruction == null ? "" : ". Último diagnóstico: " + target.obstruction))
            .until(target::inspect);
    }
    public void verifyMinimumQuantity() {
        assertEquals("1", one(QUANTITY).getAttribute("value"));
        assertFalse(one(DECREASE).isEnabled(), "No se debe permitir bajar de una unidad");
    }
    public void verifyQuantityRoundTrip() {
        verifyMinimumQuantity();
        clickable(INCREASE).click();
        await("Cantidad 2", d -> "2".equals(one(QUANTITY).getAttribute("value")));
        clickable(DECREASE).click();
        await("Cantidad 1", d -> "1".equals(one(QUANTITY).getAttribute("value")));
        verifyMinimumQuantity();
    }
    private static String xpathLiteral(String s) {
        if (!s.contains("'")) return "'" + s + "'";
        if (!s.contains("\"")) return "\"" + s + "\"";
        throw new IllegalArgumentException("ID inesperado; revisar locator.");
    }
}
