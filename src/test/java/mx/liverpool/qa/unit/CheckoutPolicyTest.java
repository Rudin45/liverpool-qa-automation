package mx.liverpool.qa.unit;

import mx.liverpool.qa.model.CheckoutPolicy;
import mx.liverpool.qa.pages.CartPage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CheckoutPolicyTest {
    private static final String BAG = "https://www.liverpool.com.mx/tienda/cart";
    private static final String DEST = "https://www.liverpool.com.mx/tienda/oneCheckout";
    private static final String ID = "checkout-payment-summary-button";

    @Test void allowOnlyBagSummary() {
        assertDoesNotThrow(() -> CheckoutPolicy.requireNavigation(BAG, "Mi bolsa", ID, "Comprar"));
    }
    @Test void rejectOrderSubmissionOrUnknownCta() {
        for (String label : new String[]{"Pagar ahora", "Confirmar pedido", "Finalizar compra", "Ir a pagar",
                "", "Comprar ahora con un clic", "Comprar ahora", "Continuar compra", "Continuar con la compra"})
            assertThrows(IllegalStateException.class, () -> CheckoutPolicy.requireNavigation(BAG, "Mi bolsa", ID, label));
    }
    @Test void rejectOtherContexts() {
        for (String url : new String[]{DEST, BAG + "/extra", BAG + "2", "http://www.liverpool.com.mx/tienda/cart"})
            assertThrows(IllegalStateException.class, () -> CheckoutPolicy.requireNavigation(url, "Mi bolsa", ID, "Comprar"));
        assertThrows(IllegalStateException.class, () -> CheckoutPolicy.requireNavigation(BAG, "Mi bolsa", "buy-now-button", "Comprar"));
        assertThrows(IllegalStateException.class, () -> CheckoutPolicy.requireNavigation(BAG, "Confirma tu compra", ID, "Comprar"));
    }
    @Test void requireExactCheckoutPathAndOrigin() {
        assertTrue(CheckoutPolicy.inCheckout(DEST));
        assertTrue(CheckoutPolicy.inCheckout(DEST + "?source=cart"));
        for (String url : new String[]{null, BAG, DEST + "/", DEST + "Extra", DEST + "/payment",
                "https://example.org/tienda/oneCheckout", "https://www.liverpool.com.mx@other.invalid/tienda/oneCheckout"})
            assertFalse(CheckoutPolicy.inCheckout(url));
    }
    @Test void cartMutationRequiresExplicitOptIn() {
        String old = System.getProperty("ALLOW_CART_MUTATION");
        try {
            System.setProperty("ALLOW_CART_MUTATION", "false");
            assertTrue(assertThrows(IllegalStateException.class, CartPage::preflight).getMessage().contains("ALLOW_CART_MUTATION"));
        } finally {
            if (old == null) System.clearProperty("ALLOW_CART_MUTATION"); else System.setProperty("ALLOW_CART_MUTATION", old);
        }
    }
}
