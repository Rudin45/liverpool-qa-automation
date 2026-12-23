package mx.liverpool.qa.config;

import java.time.Duration;

public final class Settings {
    public static final String HOME = "https://www.liverpool.com.mx/tienda/home";
    public static final String CART = "https://www.liverpool.com.mx/tienda/cart";
    private Settings() {}
    public static String get(String key, String fallback) {
        String value = System.getProperty(key, System.getenv(key));
        return value == null || value.isBlank() ? fallback : value.trim();
    }
    public static String required(String key) {
        String value = get(key, "");
        if (value.isBlank()) throw new IllegalStateException("Configura " + key + " con un valor verificado en DevTools. Consulta docs/VALIDACION_MAC.md.");
        return value;
    }
    public static boolean enabled(String key) { return Boolean.parseBoolean(get(key, "false")); }
    public static Duration timeout() { return Duration.ofSeconds(Long.parseLong(get("WAIT_SECONDS", "25"))); }
    public static Duration loginTimeout() { return Duration.ofSeconds(Long.parseLong(get("LOGIN_WAIT_SECONDS", "180"))); }
}
