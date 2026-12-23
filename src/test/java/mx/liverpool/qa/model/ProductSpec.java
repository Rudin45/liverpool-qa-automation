package mx.liverpool.qa.model;

import java.text.Normalizer;
import java.util.Locale;

public enum ProductSpec {
    BOTAS("botas hombre", ".*\\b(bota|botas)\\b.*", ".*\\bhombre\\b.*", ".*"),
    MOCASINES("mocasines hombre", ".*\\bmocasin(es)?\\b.*", ".*\\bhombre\\b.*", ".*"),
    PERFUME("perfume", ".*\\b(perfume|parfum|toilette|colonia|eau de|fragancia)\\b.*", ".*", ".*"),
    LENOVO("computadora lenovo", ".*\\b(laptop|computadora|notebook|ideapad|thinkpad|thinkcentre|legion|all in one)\\b.*", ".*", ".*\\blenovo\\b.*"),
    SONY("pantalla sony", ".*\\b(pantalla|televisor|smart tv|bravia|oled|qled|led)\\b.*", ".*", ".*\\bsony\\b.*"),
    XBOX("consola xbox", ".*\\b(consola|console)\\b.*\\bxbox\\b.*|.*\\bxbox\\b.*\\b(consola|console)\\b.*", ".*", ".*");
    private final String query, kind, audience, brand;
    ProductSpec(String query, String kind, String audience, String brand) {
        this.query = query; this.kind = kind; this.audience = audience; this.brand = brand;
    }
    public String query() { return query; }
    public boolean matches(String title, String brandText) {
        String t = normalize(title), b = normalize(brandText);
        if (this == PERFUME && t.matches(".*\\b(crema|gel|desodorante|jabon|shampoo|body mist|kit|set)\\b.*")) return false;
        if (this == LENOVO && t.matches(".*\\b(mochila|funda|cargador|mouse|teclado|soporte|adaptador)\\b.*")) return false;
        if (this == XBOX && !b.matches(".*\\b(microsoft|xbox|x box)\\b.*")) return false;
        if (this == SONY && t.matches(".*\\b(soporte|control remoto|protector|cable|audifonos)\\b.*")) return false;
        return t.matches(kind) && t.matches(audience) && (b + " " + t).matches(brand);
    }
    public static String normalize(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }
}
