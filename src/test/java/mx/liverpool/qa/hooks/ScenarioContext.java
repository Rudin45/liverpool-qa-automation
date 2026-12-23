package mx.liverpool.qa.hooks;

import mx.liverpool.qa.driver.DriverFactory;
import mx.liverpool.qa.model.SelectedProduct;
import org.openqa.selenium.WebDriver;
import java.util.ArrayList;
import java.util.List;

// PicoContainer crea una instancia nueva por escenario; sin estado estático compartido.
public class ScenarioContext {
    private WebDriver driver;
    public SelectedProduct selected;
    public final List<SelectedProduct> bag = new ArrayList<>();
    public void start() { driver = DriverFactory.create(); }
    public WebDriver driver() {
        if (driver == null) throw new IllegalStateException("No hay navegador activo.");
        return driver;
    }
    public boolean started() { return driver != null; }
    public void close() {
        if (driver != null) {
            try { driver.quit(); } finally { driver = null; }
        }
    }
}
