package tr.edu.subu.bil002.support;

import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;

/**
 * Bir senaryo boyunca adım sınıfları arasında paylaşılan durum. PicoContainer her senaryo için
 * yeni bir örnek oluşturur ve adım sınıflarının yapıcılarına enjekte eder.
 */
public class TestBaglami {

    private WebDriver surucu;
    private final Map<String, Object> notlar = new HashMap<>();

    /** Tarayıcı ilk ihtiyaç anında açılır. */
    public WebDriver surucu() {
        if (surucu == null) {
            surucu = SurucuFabrikasi.olustur();
        }
        return surucu;
    }

    public boolean surucuAcikMi() {
        return surucu != null;
    }

    public void kapat() {
        if (surucu != null) {
            surucu.quit();
            surucu = null;
        }
    }

    /** Bir adımda okunan değeri sonraki adımda karşılaştırmak için saklar (örn. listedeki fiyat). */
    public void not(String anahtar, Object deger) {
        notlar.put(anahtar, deger);
    }

    @SuppressWarnings("unchecked")
    public <T> T not(String anahtar) {
        T deger = (T) notlar.get(anahtar);
        if (deger == null) {
            throw new IllegalStateException("Senaryo bağlamında '" + anahtar + "' notu yok");
        }
        return deger;
    }
}
