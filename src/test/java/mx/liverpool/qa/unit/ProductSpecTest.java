package mx.liverpool.qa.unit;

import mx.liverpool.qa.model.ProductSpec;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductSpecTest {
    @Test void footwearMustMatchGenderAndType() {
        assertTrue(ProductSpec.BOTAS.matches("Bota de piel para hombre", "Flexi"));
        assertFalse(ProductSpec.BOTAS.matches("Bota para mujer", "Flexi"));
        assertTrue(ProductSpec.MOCASINES.matches("Mocasín de piel para hombre", "Flexi"));
        assertFalse(ProductSpec.MOCASINES.matches("Tenis para hombre", "Flexi"));
    }
    @Test void electronicsMustMatchBrandAndNotAccessories() {
        assertTrue(ProductSpec.LENOVO.matches("Laptop IdeaPad Slim", "LENOVO"));
        assertFalse(ProductSpec.LENOVO.matches("Mochila para laptop", "LENOVO"));
        assertFalse(ProductSpec.LENOVO.matches("Laptop Aspire", "ACER"));
        assertTrue(ProductSpec.SONY.matches("Pantalla Bravia 55 pulgadas", "SONY"));
        assertFalse(ProductSpec.SONY.matches("Control remoto para pantalla", "SONY"));
        assertFalse(ProductSpec.SONY.matches("Pantalla OLED", "LG"));
        assertTrue(ProductSpec.XBOX.matches("Consola Xbox Series X", "MICROSOFT"));
        assertFalse(ProductSpec.XBOX.matches("Control Xbox Series X", "MICROSOFT"));
        assertFalse(ProductSpec.XBOX.matches("Consola portátil ROG Xbox Ally", "ASUS"));
    }
    @Test void perfumeMustBeFragrance() {
        assertTrue(ProductSpec.PERFUME.matches("Eau de parfum", "RABANNE"));
        assertFalse(ProductSpec.PERFUME.matches("Gel de perfume", "Marca"));
        assertFalse(ProductSpec.PERFUME.matches("Set eau de parfum", "Marca"));
    }
    @Test void normalizeAccentsCaseAndWhitespace() {
        assertEquals("mocasin de piel", ProductSpec.normalize("  MOCASÍN de  piel "));
        assertEquals("", ProductSpec.normalize(null));
    }
}
