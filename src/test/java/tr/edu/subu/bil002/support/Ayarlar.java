package tr.edu.subu.bil002.support;

import java.time.Duration;

/**
 * Çalıştırma ayarları. Maven'dan sistem özelliği olarak gelir:
 * {@code mvn test -Dbrowser=edge -Dheadless=false}.
 */
public final class Ayarlar {

    /** Açık beklemelerin (WebDriverWait) üst sınırı. */
    public static final Duration BEKLEME = Duration.ofSeconds(10);

    private Ayarlar() {
    }

    public static String tarayici() {
        return System.getProperty("browser", "chrome").trim().toLowerCase();
    }

    public static boolean basliksiz() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    public static String temelAdres() {
        String adres = System.getProperty("baseUrl", "https://www.saucedemo.com").trim();
        return adres.endsWith("/") ? adres.substring(0, adres.length() - 1) : adres;
    }
}
