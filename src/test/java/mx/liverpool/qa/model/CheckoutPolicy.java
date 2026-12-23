package mx.liverpool.qa.model;

import java.net.URI;

public final class CheckoutPolicy {
    private CheckoutPolicy() {}
    private static boolean at(String url, String path) {
        if (url == null) return false;
        try {
            URI uri = URI.create(url);
            return "https".equals(uri.getScheme()) && "www.liverpool.com.mx".equals(uri.getRawAuthority())
                && path.equals(uri.getRawPath());
        } catch (IllegalArgumentException invalid) { return false; }
    }
    public static boolean inBag(String url) { return at(url, "/tienda/cart"); }
    public static boolean inCheckout(String url) { return at(url, "/tienda/oneCheckout"); }

    public static void requireNavigation(String url, String heading, String testId, String label) {
        if (!inBag(url) || !"Mi bolsa".equals(heading)
                || !"checkout-payment-summary-button".equals(testId) || !"Comprar".equals(label)) {
            throw new IllegalStateException("Solo se permite Comprar en el resumen de Mi bolsa");
        }
    }
}
