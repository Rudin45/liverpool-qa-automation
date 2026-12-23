package mx.liverpool.qa.pages;

import mx.liverpool.qa.model.ProductSpec;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.Set;

public final class CookieConsentComponent extends BasePage {
    private static final By DIALOG = By.cssSelector("[data-testid='ml-cookie-consent-ml-cookie-consent']");
    private static final By CLOSE = By.cssSelector("button[data-testid='ml-cookie-consent-ml-cookie-consent-close-button']");
    private static final Set<String> REJECT = Set.of("rechazar", "rechazar todas", "rechazar cookies opcionales",
        "rechazar las cookies opcionales", "solo necesarias", "solo cookies necesarias");

    public CookieConsentComponent(WebDriver driver) { super(driver); }

    public boolean dismissIfPresent() {
        if (visible(DIALOG).isEmpty()) return false;
        await("Rechazar cookies opcionales o cerrar el aviso", d -> {
            List<WebElement> dialogs = visible(DIALOG);
            if (dialogs.isEmpty()) return true;
            if (dialogs.size() > 1) throw new IllegalStateException("Varios avisos de cookies visibles");
            WebElement dialog = dialogs.get(0);
            List<WebElement> reject = dialog.findElements(By.tagName("button")).stream()
                .filter(WebElement::isDisplayed)
                .filter(button -> REJECT.contains(ProductSpec.normalize(button.getAccessibleName())))
                .toList();
            List<WebElement> actions = reject.isEmpty()
                ? dialog.findElements(CLOSE).stream().filter(WebElement::isDisplayed).toList() : reject;
            if (actions.size() > 1) throw new IllegalStateException("Acción de cookies ambigua");
            if (actions.isEmpty() || !actions.get(0).isEnabled()) return false;
            actions.get(0).click();
            return true;
        });
        await("El aviso de cookies debe desaparecer", ExpectedConditions.invisibilityOfElementLocated(DIALOG));
        return true;
    }
}
