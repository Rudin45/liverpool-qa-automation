package mx.liverpool.qa.hooks;

import io.cucumber.java.*;
import mx.liverpool.qa.config.Settings;
import mx.liverpool.qa.pages.CartPage;
import org.openqa.selenium.*;

public class Hooks {
    private final ScenarioContext ctx;
    public Hooks(ScenarioContext ctx) { this.ctx = ctx; }
    @Before
    public void before(Scenario scenario) {
        if (!Settings.enabled("RUN_LIVE")) throw new IllegalStateException("RUN_LIVE=true requerido para acceder al sitio real.");
        if (scenario.getSourceTagNames().contains("@authenticated")) {
            Settings.required("LIVERPOOL_ACCOUNT_LABEL");
            CartPage.preflight();
        }
        ctx.start();
    }
    @After
    public void after(Scenario scenario) {
        if (!ctx.started()) return;
        try {
            if (scenario.isFailed() && Settings.enabled("EVIDENCE_SCREENSHOTS") &&
                !scenario.getSourceTagNames().contains("@authenticated")) {
                scenario.attach(((TakesScreenshot)ctx.driver()).getScreenshotAs(OutputType.BYTES), "image/png", "failure");
            }
            if (scenario.getSourceTagNames().contains("@authenticated")) {
                scenario.log("Por privacidad no se capturan pantallas de una cuenta autenticada. Revisa y limpia la bolsa de prueba manualmente.");
            }
        } catch (WebDriverException e) {
            scenario.log("No fue posible obtener captura; revisar log técnico.");
        } finally { ctx.close(); }
    }
}
