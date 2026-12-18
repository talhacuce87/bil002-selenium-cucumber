package tr.edu.subu.bil002.support;

import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Seçilen tarayıcı için WebDriver oluşturur. Sürücü ikilileri Selenium Manager tarafından
 * kendiliğinden indirilir; elle chromedriver kurmaya gerek yoktur.
 */
public final class SurucuFabrikasi {

    private static final String PENCERE = "--window-size=1366,900";

    private SurucuFabrikasi() {
    }

    public static WebDriver olustur() {
        boolean basliksiz = Ayarlar.basliksiz();
        switch (Ayarlar.tarayici()) {
            case "edge":
                return new EdgeDriver(chromiumAyarla(new EdgeOptions(), basliksiz));
            case "firefox":
                FirefoxOptions firefox = new FirefoxOptions();
                if (basliksiz) {
                    firefox.addArguments("-headless");
                }
                firefox.addArguments("-width=1366", "-height=900");
                return new FirefoxDriver(firefox);
            case "chrome":
            default:
                return new ChromeDriver(chromiumAyarla(new ChromeOptions(), basliksiz));
        }
    }

    private static <T extends ChromiumOptions<?>> T chromiumAyarla(T secenekler, boolean basliksiz) {
        if (basliksiz) {
            secenekler.addArguments("--headless=new");
        }
        secenekler.addArguments(PENCERE, "--incognito", "--disable-notifications",
                "--disable-features=PasswordLeakDetection,PasswordCheck");
        // Demo şifresi (secret_sauce) sızıntı listelerinde olduğu için Chrome "şifrenizi değiştirin"
        // penceresi açıp tıklamaları engelleyebiliyor; şifre yöneticisini kapatıyoruz.
        secenekler.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return secenekler;
    }
}
