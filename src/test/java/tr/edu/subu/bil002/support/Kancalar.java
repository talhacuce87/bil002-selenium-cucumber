package tr.edu.subu.bil002.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;

/**
 * Senaryo kancaları: başarısız senaryoda ekran görüntüsü alınır, Cucumber HTML raporuna eklenir ve
 * {@code target/ekran-goruntuleri/} altına kaydedilir; ardından tarayıcı kapatılır.
 */
public class Kancalar {

    private static final Path GORUNTU_DIZINI = Path.of("target", "ekran-goruntuleri");

    private final TestBaglami baglam;

    public Kancalar(TestBaglami baglam) {
        this.baglam = baglam;
    }

    @After
    public void senaryoSonu(Scenario senaryo) {
        try {
            if (senaryo.isFailed() && baglam.surucuAcikMi()) {
                byte[] goruntu = ((TakesScreenshot) baglam.surucu()).getScreenshotAs(OutputType.BYTES);
                senaryo.attach(goruntu, "image/png", senaryo.getName());
                kaydet(senaryo.getName(), goruntu);
            }
        } catch (WebDriverException | IOException e) {
            senaryo.log("Ekran görüntüsü alınamadı: " + e.getMessage());
        } finally {
            baglam.kapat();
        }
    }

    private static void kaydet(String senaryoAdi, byte[] goruntu) throws IOException {
        Files.createDirectories(GORUNTU_DIZINI);
        String dosya = senaryoAdi.replaceAll("[^\\p{L}\\p{N}]+", "_") + "_" + System.currentTimeMillis() + ".png";
        Files.write(GORUNTU_DIZINI.resolve(dosya), goruntu);
    }
}
