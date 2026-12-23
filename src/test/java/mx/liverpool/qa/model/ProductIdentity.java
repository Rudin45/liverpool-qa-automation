package mx.liverpool.qa.model;

import java.net.URI;
import java.util.Optional;
import java.util.regex.Pattern;

public final class ProductIdentity {
    private static final Pattern PDP = Pattern.compile("/tienda/pdp/[^/]+/([0-9]+)/?");
    private ProductIdentity() {}

    public static Optional<String> code(String url) {
        if (url == null) return Optional.empty();
        try {
            URI uri = URI.create(url);
            if (!"https".equalsIgnoreCase(uri.getScheme()) ||
                !"www.liverpool.com.mx".equalsIgnoreCase(uri.getHost())) return Optional.empty();
            var match = PDP.matcher(uri.getRawPath());
            return match.matches() ? Optional.of(match.group(1)) : Optional.empty();
        } catch (IllegalArgumentException invalid) {
            return Optional.empty();
        }
    }

    public static boolean matchesName(SelectedProduct product, String cartTitle) {
        String title = ProductSpec.normalize(product.title());
        String actual = ProductSpec.normalize(cartTitle);
        String brand = ProductSpec.normalize(product.brand());
        if (title.isBlank() || actual.isBlank()) return false;
        if (title.equals(actual)) return true;
        if (brand.isBlank()) return false;
        // Solo se admite insertar la marca completa una vez entre palabras.
        String token = " " + brand + " ";
        String padded = " " + actual + " ";
        int at = padded.indexOf(token);
        return at >= 0 && !(" " + title + " ").contains(token)
            && (padded.substring(0, at) + " " + padded.substring(at + token.length())).trim().equals(title);
    }
}
