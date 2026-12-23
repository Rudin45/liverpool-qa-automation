package mx.liverpool.qa.unit;

import mx.liverpool.qa.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductIdentityTest {
    private static final String PDP = "https://www.liverpool.com.mx/tienda/pdp/";
    private static final SelectedProduct BOOT = new SelectedProduct(ProductSpec.BOTAS,
        "Bota Vaqueras de piel para hombre", "CALIFORNIA", PDP + "bota/99987467803");

    @Test void sameCodeWithDifferentSlugAndTracking() {
        var code = ProductIdentity.code(BOOT.url());
        assertEquals("99987467803", code.orElseThrow());
        assertEquals(code, ProductIdentity.code(PDP + "bota-caf%C3%A9/99987467803/?sku=345#detalle"));
    }
    @Test void differentCodesRemainDistinct() {
        assertNotEquals(ProductIdentity.code(BOOT.url()), ProductIdentity.code(PDP + "bota/99987467804"));
        assertNotEquals(ProductIdentity.code(PDP + "bota/001"), ProductIdentity.code(PDP + "bota/1"));
    }
    @Test void invalidLinksHaveNoIdentity() {
        for (String invalid : new String[]{null, " ", PDP + "bota/?id=123", PDP + "bota/12a",
                "https://www.liverpool.com.mx/tienda/cart/123", "https://example.org/tienda/pdp/bota/123"}) {
            assertTrue(ProductIdentity.code(invalid).isEmpty());
        }
    }
    @Test void acceptsOriginalAndCommercialName() {
        assertTrue(ProductIdentity.matchesName(BOOT, BOOT.title()));
        assertTrue(ProductIdentity.matchesName(BOOT, "Bota California Vaqueras de piel para hombre"));
    }
    @Test void acceptsWholeMultiwordBrandAndAccents() {
        var item = new SelectedProduct(ProductSpec.MOCASINES, "Mocasín para hombre", "Dos Palabras", PDP + "m/101");
        assertTrue(ProductIdentity.matchesName(item, "DOS PALABRAS - Mocasin para hombre"));
        assertFalse(ProductIdentity.matchesName(item, "Mocasín Dos para hombre"));
    }
    @Test void rejectsDifferentBrandOrProduct() {
        assertFalse(ProductIdentity.matchesName(BOOT, "Bota CaliforniaX Vaqueras de piel para hombre"));
        assertFalse(ProductIdentity.matchesName(BOOT, "Bota California Vaqueras de piel para mujer"));
        assertFalse(ProductIdentity.matchesName(BOOT, ""));
    }
}
