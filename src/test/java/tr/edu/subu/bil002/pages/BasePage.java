package tr.edu.subu.bil002.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import tr.edu.subu.bil002.support.Ayarlar;

/**
 * Tüm sayfa nesnelerinin ortak tabanı. Bütün beklemeler burada {@link WebDriverWait} +
 * {@link ExpectedConditions} ile yapılır; projede {@code Thread.sleep} veya örtük bekleme yoktur.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Ayarlar.BEKLEME);
    }

    protected WebElement gorunur(By konum) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(konum));
    }

    protected List<WebElement> hepsiGorunur(By konum) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(konum));
    }

    protected void tikla(By konum) {
        wait.until(ExpectedConditions.elementToBeClickable(konum)).click();
    }

    protected void tikla(WebElement oge) {
        wait.until(ExpectedConditions.elementToBeClickable(oge)).click();
    }

    /** Alanı temizleyip yazar; boş metin alanı boş bırakır (boş alan doğrulaması senaryoları için). */
    protected void yaz(By konum, String metin) {
        WebElement alan = gorunur(konum);
        alan.clear();
        if (metin != null && !metin.isEmpty()) {
            alan.sendKeys(metin);
        }
    }

    protected String metin(By konum) {
        return gorunur(konum).getText().trim();
    }

    protected boolean mevcutMu(By konum) {
        return !driver.findElements(konum).isEmpty();
    }

    protected void adresBekle(String parca) {
        wait.until(ExpectedConditions.urlContains(parca));
    }

    public String adres() {
        return driver.getCurrentUrl();
    }

    /** "$29.99" veya "Item total: $39.98" biçimindeki metinden tutarı çıkarır. */
    protected static BigDecimal tutar(String metin) {
        int dolar = metin.lastIndexOf('$');
        return new BigDecimal(metin.substring(dolar + 1).trim());
    }

    /** XPath içinde güvenle kullanılacak metin sabiti. */
    protected static String xpathMetni(String metin) {
        if (!metin.contains("'")) {
            return "'" + metin + "'";
        }
        return "concat('" + metin.replace("'", "', \"'\", '") + "')";
    }
}
