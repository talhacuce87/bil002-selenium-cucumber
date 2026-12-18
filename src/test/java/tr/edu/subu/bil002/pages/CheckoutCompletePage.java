package tr.edu.subu.bil002.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Ödeme tamamlandı sayfası (/checkout-complete.html). */
public class CheckoutCompletePage extends StorePage {

    private static final By ONAY_BASLIGI = By.cssSelector("[data-test='complete-header']");
    private static final By URUNLERE_DON = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public CheckoutCompletePage yuklenmesiniBekle() {
        adresBekle("/checkout-complete.html");
        gorunur(ONAY_BASLIGI);
        return this;
    }

    public String onayMesaji() {
        return metin(ONAY_BASLIGI);
    }

    public InventoryPage urunlereDon() {
        tikla(URUNLERE_DON);
        return new InventoryPage(driver).yuklenmesiniBekle();
    }
}
