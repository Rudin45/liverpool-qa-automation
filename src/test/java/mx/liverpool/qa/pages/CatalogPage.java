package mx.liverpool.qa.pages;

import mx.liverpool.qa.model.*;
import org.openqa.selenium.*;
import java.net.URI;
import java.util.*;

public class CatalogPage extends BasePage {
    private static final By HEADING = By.cssSelector("main h1");
    private static final By LINKS = By.cssSelector("main a[href*='/tienda/pdp/']");
    public CatalogPage(WebDriver driver) { super(driver); }
    public void awaitQuery(String query) {
        String expected = ProductSpec.normalize(query);
        await("Título del catálogo para: " + query, d -> visible(HEADING).stream().anyMatch(e -> ProductSpec.normalize(text(e)).equals(expected)));
    }
    public SelectedProduct select(ProductSpec spec) {
        SelectedProduct product = await("Producto relevante disponible en primera página: " + spec, d -> {
            for (WebElement link : visible(LINKS)) {
                List<WebElement> names = link.findElements(By.tagName("h3"));
                List<WebElement> brands = link.findElements(By.tagName("h4"));
                if (names.isEmpty()) continue;
                String title = text(names.get(0));
                String brand = brands.isEmpty() ? "" : text(brands.get(0));
                String href = link.getAttribute("href");
                if (spec.matches(title, brand) && href != null && isLiverpoolPdp(href))
                    return new SelectedProduct(spec, title, brand, href);
            }
            return null;
        });
        Set<String> initial = driver.getWindowHandles();
        CookieConsentComponent consent = new CookieConsentComponent(driver);
        consent.dismissIfPresent();
        try {
            productLink(product).click();
        } catch (ElementClickInterceptedException intercepted) {
            // El aviso puede aparecer después de localizar la tarjeta.
            if (!consent.dismissIfPresent()) throw intercepted;
            productLink(product).click();
        }
        await("Navegación a ficha del producto", d -> {
            Set<String> now = new HashSet<>(d.getWindowHandles());
            now.removeAll(initial);
            if (now.size() == 1) d.switchTo().window(now.iterator().next());
            else if (now.size() > 1) throw new IllegalStateException("Se abrieron varias ventanas inesperadas.");
            return isLiverpoolPdp(d.getCurrentUrl()) &&
                visible(ProductPage.TITLE).stream().anyMatch(e -> ProductSpec.normalize(text(e)).equals(ProductSpec.normalize(product.title())));
        });
        return product;
    }
    public boolean exactQueryInProductTitles(String query) {
        String expected = ProductSpec.normalize(query);
        await("Catálogo cargado para verificar coincidencias", d -> !visible(LINKS).isEmpty() || visible(By.cssSelector("main p")).stream().anyMatch(e -> ProductSpec.normalize(text(e)).equals("0 articulos")));
        return visible(LINKS).stream().flatMap(e -> e.findElements(By.tagName("h3")).stream())
            .anyMatch(e -> ProductSpec.normalize(text(e)).contains(expected));
    }
    private static boolean isLiverpoolPdp(String url) {
        try { URI uri = URI.create(url); return "https".equals(uri.getScheme()) && "www.liverpool.com.mx".equals(uri.getHost()) && uri.getPath().startsWith("/tienda/pdp/"); }
        catch (IllegalArgumentException e) { return false; }
    }
    private WebElement productLink(SelectedProduct product) {
        return await("Enlace del producto seleccionado: " + product.url(), d ->
            visible(LINKS).stream()
                .filter(link -> product.url().equals(link.getAttribute("href")))
                .filter(link -> !link.findElements(By.tagName("h3")).isEmpty())
                .filter(WebElement::isEnabled)
                .findFirst().orElse(null));
    }
}
