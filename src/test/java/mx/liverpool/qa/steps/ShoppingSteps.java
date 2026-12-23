package mx.liverpool.qa.steps;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.*;
import mx.liverpool.qa.hooks.ScenarioContext;
import mx.liverpool.qa.model.*;
import mx.liverpool.qa.pages.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ShoppingSteps {
    private final ScenarioContext ctx;
    private Scenario scenario;

    @Before("@F01")
    public void captureScenario(Scenario current) { scenario = current; }

    public ShoppingSteps(ScenarioContext ctx) { this.ctx = ctx; }
    private HomePage home() { return new HomePage(ctx.driver()); }
    private CatalogPage catalog() { return new CatalogPage(ctx.driver()); }
    private ProductPage product() { return new ProductPage(ctx.driver()); }
    private CartPage cart() { return new CartPage(ctx.driver()); }

    @Given("I open Liverpool as a guest")
    public void guest() { home().open(); }
    @Given("I have an authenticated test account with an empty bag")
    public void authenticated() {
        home().openForAuthentication();
        home().openBag();
        cart().verifyEmpty();
        home().open();
        home().assertAuthenticated();
    }
    @When("I search for and open a product from {string}")
    public void searchAndOpen(String type) {
        ProductSpec spec = ProductSpec.valueOf(type);
        home().search(spec.query());
        catalog().awaitQuery(spec.query());
        ctx.selected = catalog().select(spec);
    }
    @Then("the product detail matches the requested category")
    public void validateProduct() { product().verify(ctx.selected); }
    @When("I search for {string}")
    public void search(String query) {
        home().search(query);
        catalog().awaitQuery(query);
    }
    @Then("the catalog has no product title matching {string}")
    public void noExactMatch(String query) {
        assertFalse(catalog().exactQueryInProductTitles(query), "No debe haber un título que coincida con el término inexistente.");
    }
    @When("I open the shopping bag")
    public void openBag() { home().openBag(); }
    @Then("the bag is empty")
    public void empty() { cart().verifyEmpty(); }
    @Then("the product quantity cannot decrease below one")
    public void minQuantity() { product().verifyMinimumQuantity(); }
    @Then("I can change quantity from one to two and back to one")
    public void quantityRoundTrip() { product().verifyQuantityRoundTrip(); }
    @When("I add one product from each requested category")
    public void addCategories(io.cucumber.datatable.DataTable table) {
        for (String type : table.asList(String.class)) {
            long start = System.nanoTime();
            String prefix = "[" + type + "] ";
            String stage = "apertura y autenticación";
            scenario.log(prefix + "Inicio");
            try {
                home().open();
                home().assertAuthenticated();
                stage = "búsqueda y selección";
                searchAndOpen(type);
                String code = ProductIdentity.code(ctx.selected.url()).orElseThrow(
                    () -> new AssertionError("Código de producto inválido"));
                prefix = "[" + type + " " + code + "] ";
                scenario.log(prefix + "Producto seleccionado");
                stage = "validación de ficha";
                product().verify(ctx.selected);
                stage = "configuración de variante y cantidad";
                product().configureOneUnit();
                scenario.log(prefix + "Configuración validada, cantidad 1");
                stage = "agregado y confirmación";
                product().addOnce();
                scenario.log(prefix + "Agregado confirmado");
                ctx.bag.add(ctx.selected);
                stage = "verificación de bolsa";
                cart().openDirect();
                cart().verifyItems(ctx.bag);
                scenario.log(prefix + "Bolsa verificada, cantidad 1");
            } catch (RuntimeException | AssertionError failure) {
                scenario.log(prefix + "Fallo durante " + stage);
                throw failure;
            } finally {
                scenario.log(prefix + "Duración en ms: " + (System.nanoTime() - start) / 1_000_000);
            }
        }
    }
    @Then("the bag contains exactly the six selected products with one unit each")
    public void verifySix() {
        assertEquals(6, ctx.bag.size());
        assertEquals(6, ctx.bag.stream().map(SelectedProduct::spec).distinct().count());
        cart().verifyItems(List.copyOf(ctx.bag));
    }
    @When("I proceed from the bag to the pre-payment checkout")
    public void checkout() { cart().reachCheckout(); }
    @Then("the automated flow stops without submitting an order")
    public void stop() {
        // Solo consulta el marcador positivo; no existe ninguna acción de pago.
        cart().verifyPrePaymentDestination();
    }
}
