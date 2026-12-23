package mx.liverpool.qa.pages;

import mx.liverpool.qa.config.Settings;
import mx.liverpool.qa.model.SelectedProduct;
import mx.liverpool.qa.model.ProductIdentity;
import mx.liverpool.qa.model.CheckoutPolicy;
import org.openqa.selenium.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class CartPage extends BasePage {
    private static final By TITLE = By.cssSelector("main h1");
    private static final By EMPTY = By.xpath("//main//p[normalize-space()='No hay artículos en la bolsa']");
    public CartPage(WebDriver driver) { super(driver); }
    public void openDirect() { driver.get(Settings.CART); awaitOpen(); }
    public void awaitOpen() {
        await("Pantalla Mi bolsa", d -> CheckoutPolicy.inBag(d.getCurrentUrl()) &&
            visible(TITLE).stream().anyMatch(e -> "Mi bolsa".equals(text(e))));
    }
    public void verifyEmpty() { awaitOpen(); one(EMPTY); }
    public static void preflight() {
        if (!Settings.enabled("ALLOW_CART_MUTATION")) throw new IllegalStateException("Se requiere ALLOW_CART_MUTATION=true para modificar la bolsa.");
        Settings.required("ADD_CONFIRM_CSS");
        Settings.required("CART_ITEM_CSS");
        Settings.required("CART_ITEM_NAME_CSS");
        Settings.required("CART_ITEM_QUANTITY_CSS");
        Settings.required("CART_CHECKOUT_CSS");
        Settings.required("CART_CHECKOUT_LABEL");
        if (Settings.enabled("ALLOW_CHECKOUT_NAVIGATION")) validateNavigationConfig();
    }
    public void verifyItems(List<SelectedProduct> expected) {
        awaitOpen();
        By items = By.cssSelector(Settings.required("CART_ITEM_CSS"));
        By name = By.cssSelector(Settings.required("CART_ITEM_NAME_CSS"));
        By quantity = By.cssSelector(Settings.required("CART_ITEM_QUANTITY_CSS"));
        Map<String, SelectedProduct> products = new HashMap<>();
        for (SelectedProduct product : expected) {
            String code = ProductIdentity.code(product.url()).orElseThrow(
                () -> new AssertionError("La ficha seleccionada no tiene código válido"));
            assertNull(products.put(code, product), "Código de producto repetido en la selección");
        }
        await("Cada producto esperado en bolsa, sin artículos adicionales y cantidad 1", d -> {
            List<WebElement> rows = visible(items);
            if (rows.size() != expected.size()) return false;
            Map<String, SelectedProduct> remaining = new HashMap<>(products);
            for (WebElement row : rows) {
                List<WebElement> ns = row.findElements(name).stream().filter(WebElement::isDisplayed).toList();
                List<WebElement> qs = row.findElements(quantity).stream().filter(WebElement::isDisplayed).toList();
                if (ns.size() != 1 || qs.size() != 1) return false;
                WebElement q = qs.get(0);
                String value = q.getAttribute("value");
                if (value == null || value.isBlank()) value = text(q);
                if (!"1".equals(value.trim())) return false;
                WebElement link = ns.get(0);
                String code = ProductIdentity.code(link.getAttribute("href")).orElse(null);
                SelectedProduct product = remaining.remove(code);
                if (product == null || !ProductIdentity.matchesName(product, text(link))) return false;
            }
            return remaining.isEmpty();
        });
    }
    private static final String CONTROL = "main [data-testid='checkout-payment-summary'] button[data-testid='checkout-payment-summary-button']";
    private static final String ROOT = "[data-testid='one-checkout-page-page']";
    private static final By HEADING = By.cssSelector(ROOT + " > div > div > div > p");
    private static final By CHECKOUT_ROWS = By.cssSelector(ROOT + " main div[data-testid^='ml-card-product-mybag-']:has(span[data-testid$='-brand'])");
    private static final By CHECKOUT_NAME = By.cssSelector("span[data-testid$='-brand']");

    private Map<String,String> lines(By rows, By name) {
        Map<String,String> result = new HashMap<>();
        By quantity = By.cssSelector(Settings.required("CART_ITEM_QUANTITY_CSS"));
        for (WebElement row : visible(rows)) {
            String id = row.getDomAttribute("data-testid");
            List<WebElement> names = row.findElements(name).stream().filter(WebElement::isDisplayed).toList();
            List<WebElement> counts = row.findElements(quantity).stream().filter(WebElement::isDisplayed).toList();
            if (id == null || id.isBlank() || names.size() != 1 || counts.size() != 1
                    || !"1".equals(counts.get(0).getDomProperty("value"))) return Map.of();
            String title = text(names.get(0));
            if (title.isBlank() || result.put(id, title) != null) return Map.of();
        }
        return result.size() == 6 ? result : Map.of();
    }

    public void reachCheckout() {
        awaitOpen();
        if (!Settings.enabled("ALLOW_CHECKOUT_NAVIGATION"))
            throw new IllegalStateException("Navegación al checkout desactivada");
        validateNavigationConfig();
        By rows = By.cssSelector(Settings.required("CART_ITEM_CSS"));
        By name = By.cssSelector(Settings.required("CART_ITEM_NAME_CSS"));
        Map<String,String> expected = await("Seis filas únicas de una unidad antes de navegar", d -> {
            Map<String,String> snapshot = lines(rows, name);
            return snapshot.isEmpty() ? null : snapshot;
        });
        WebElement button = clickable(By.cssSelector(CONTROL));
        String heading = text(one(TITLE));
        CheckoutPolicy.requireNavigation(driver.getCurrentUrl(), heading, button.getDomAttribute("data-testid"), text(button));
        button.click();
        verifyPrePaymentDestination();
        await("Las seis filas conservan identificador, nombre y cantidad en checkout", d ->
            atDestination() && lines(CHECKOUT_ROWS, CHECKOUT_NAME).equals(expected));
    }

    private static void validateNavigationConfig() {
        if (!CONTROL.equals(Settings.required("CART_CHECKOUT_CSS"))
                || !"Comprar".equals(Settings.required("CART_CHECKOUT_LABEL"))
                || !ROOT.equals(Settings.required("CHECKOUT_DESTINATION_CSS")))
            throw new IllegalStateException("Configuración distinta del resumen y checkout inspeccionados");
    }
    private boolean atDestination() {
        if (!CheckoutPolicy.inCheckout(driver.getCurrentUrl()) || visible(By.cssSelector(ROOT)).size() != 1) return false;
        List<WebElement> headings = visible(HEADING);
        return headings.size() == 1 && "Confirma tu compra".equals(text(headings.get(0)));
    }
    public void verifyPrePaymentDestination() {
        await("Ruta oneCheckout y encabezado Confirma tu compra", d -> atDestination());
    }
}
