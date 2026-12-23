package mx.liverpool.qa.pages;

import mx.liverpool.qa.config.Settings;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.List;
import java.util.function.Function;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Settings.timeout());
        wait.ignoring(StaleElementReferenceException.class);
    }
    protected List<WebElement> visible(By locator) {
        return driver.findElements(locator).stream().filter(WebElement::isDisplayed).toList();
    }
    protected WebElement one(By locator) {
        return await("Un único elemento visible: " + locator, d -> {
            List<WebElement> elements = visible(locator);
            if (elements.size() > 1) throw new IllegalStateException("Selector ambiguo: " + locator);
            return elements.size() == 1 ? elements.get(0) : null;
        });
    }
    protected WebElement clickable(By locator) {
        return await("Un único elemento habilitado: " + locator, d -> {
            List<WebElement> elements = visible(locator);
            if (elements.size() > 1) throw new IllegalStateException("Selector ambiguo: " + locator);
            return elements.size() == 1 && elements.get(0).isEnabled() ? elements.get(0) : null;
        });
    }
    protected <T> T await(String diagnostic, Function<WebDriver,T> condition) {
        return wait.withMessage(diagnostic).until(condition);
    }
    protected static String text(WebElement element) { return element.getText().trim(); }
}
