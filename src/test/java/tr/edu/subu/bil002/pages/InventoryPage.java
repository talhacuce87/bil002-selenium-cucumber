package tr.edu.subu.bil002.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/** Ürün listesi sayfası (/inventory.html): ürün kartları, sıralama ve sepete ekleme/çıkarma. */
public class InventoryPage extends StorePage {

    private static final By URUN_KARTI = By.cssSelector("[data-test='inventory-item']");
    private static final By URUN_ADI = By.cssSelector("[data-test='inventory-item-name']");
    private static final By URUN_FIYATI = By.cssSelector("[data-test='inventory-item-price']");
    private static final By SIRALAMA = By.cssSelector("[data-test='product-sort-container']");
    private static final By SECILI_SIRALAMA = By.cssSelector("[data-test='active-option']");
    private static final By KART_DUGMESI = By.cssSelector("button.btn_inventory");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage yuklenmesiniBekle() {
        adresBekle("/inventory.html");
        // SPA: adres, içerik çizilmeden değişir; yalnızca liste sayfasında olan sıralama kutusu beklenir
        gorunur(SIRALAMA);
        hepsiGorunur(URUN_KARTI);
        return this;
    }

    public List<String> urunAdlari() {
        return hepsiGorunur(URUN_ADI).stream().map(e -> e.getText().trim()).toList();
    }

    public List<BigDecimal> urunFiyatlari() {
        return hepsiGorunur(URUN_FIYATI).stream().map(e -> tutar(e.getText())).toList();
    }

    /** Sıralama seçilir ve seçimin sayfaya yansıması (etkin seçenek metni) beklenir. */
    public void sirala(String gorunenSecenek) {
        new Select(gorunur(SIRALAMA)).selectByVisibleText(gorunenSecenek);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(SECILI_SIRALAMA, gorunenSecenek));
    }

    public BigDecimal urunFiyati(String urunAdi) {
        return tutar(urunKarti(urunAdi).findElement(URUN_FIYATI).getText());
    }

    /** Ürünü sepete ekler; düğmenin "Remove"a dönmesi işlemin tamamlandığının işaretidir. */
    public InventoryPage sepeteEkle(String urunAdi) {
        return kartDugmesineBas(urunAdi, "Add to cart", "Remove");
    }

    public InventoryPage sepettenCikar(String urunAdi) {
        return kartDugmesineBas(urunAdi, "Remove", "Add to cart");
    }

    public String kartDugmesiMetni(String urunAdi) {
        return urunKarti(urunAdi).findElement(KART_DUGMESI).getText().trim();
    }

    public ProductDetailPage urunDetayiniAc(String urunAdi) {
        WebElement baslik = urunKarti(urunAdi).findElement(URUN_ADI);
        tikla(baslik);
        wait.until(ExpectedConditions.stalenessOf(baslik));
        return new ProductDetailPage(driver).yuklenmesiniBekle();
    }

    private InventoryPage kartDugmesineBas(String urunAdi, String beklenenMetin, String sonrakiMetin) {
        WebElement dugme = urunKarti(urunAdi).findElement(KART_DUGMESI);
        if (!dugme.getText().trim().equals(beklenenMetin)) {
            throw new IllegalStateException(urunAdi + " düğmesi '" + beklenenMetin + "' değil: " + dugme.getText());
        }
        tikla(dugme);
        By yeniDugme = By.xpath(kartXpath(urunAdi) + "//button[normalize-space()=" + xpathMetni(sonrakiMetin) + "]");
        gorunur(yeniDugme);
        return this;
    }

    private WebElement urunKarti(String urunAdi) {
        return gorunur(By.xpath(kartXpath(urunAdi)));
    }

    private static String kartXpath(String urunAdi) {
        return "//div[@data-test='inventory-item'][.//div[@data-test='inventory-item-name' and normalize-space()="
                + xpathMetni(urunAdi) + "]]";
    }
}
