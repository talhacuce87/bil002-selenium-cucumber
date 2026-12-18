package tr.edu.subu.bil002.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Ödeme 2. adım (/checkout-step-two.html): sipariş özeti, ara toplam, vergi ve genel toplam. */
public class CheckoutOverviewPage extends StorePage {

    private static final By URUN_ADI = By.cssSelector("[data-test='inventory-item-name']");
    private static final By URUN_FIYATI = By.cssSelector("[data-test='inventory-item-price']");
    private static final By ARA_TOPLAM = By.cssSelector("[data-test='subtotal-label']");
    private static final By VERGI = By.cssSelector("[data-test='tax-label']");
    private static final By GENEL_TOPLAM = By.cssSelector("[data-test='total-label']");
    private static final By TAMAMLA = By.id("finish");
    private static final By VAZGEC = By.id("cancel");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutOverviewPage yuklenmesiniBekle() {
        adresBekle("/checkout-step-two.html");
        gorunur(GENEL_TOPLAM);
        return this;
    }

    public List<String> urunAdlari() {
        return hepsiGorunur(URUN_ADI).stream().map(e -> e.getText().trim()).toList();
    }

    public List<BigDecimal> urunFiyatlari() {
        return hepsiGorunur(URUN_FIYATI).stream().map(e -> tutar(e.getText())).toList();
    }

    public BigDecimal araToplam() {
        return tutar(metin(ARA_TOPLAM));
    }

    public BigDecimal vergi() {
        return tutar(metin(VERGI));
    }

    public BigDecimal genelToplam() {
        return tutar(metin(GENEL_TOPLAM));
    }

    public CheckoutCompletePage siparisiTamamla() {
        tikla(TAMAMLA);
        return new CheckoutCompletePage(driver).yuklenmesiniBekle();
    }

    public InventoryPage vazgec() {
        tikla(VAZGEC);
        return new InventoryPage(driver).yuklenmesiniBekle();
    }
}
