package tr.edu.subu.bil002.pages;

import java.math.BigDecimal;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Ürün detay sayfası (/inventory-item.html?id=…): ad, açıklama, fiyat ve sepet düğmesi. */
public class ProductDetailPage extends StorePage {

    // Liste sayfasıyla aynı data-test değerleri kullanıldığı için detay sayfasına özgü sınıflar seçildi
    private static final By URUN_ADI = By.cssSelector(".inventory_details_name");
    private static final By URUN_FIYATI = By.cssSelector(".inventory_details_price");
    private static final By SEPET_DUGMESI = By.cssSelector("button.btn_inventory");
    private static final By URUNLERE_DON = By.id("back-to-products");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public ProductDetailPage yuklenmesiniBekle() {
        adresBekle("/inventory-item.html");
        gorunur(URUNLERE_DON);
        gorunur(URUN_ADI);
        return this;
    }

    public String urunAdi() {
        return metin(URUN_ADI);
    }

    public BigDecimal urunFiyati() {
        return tutar(metin(URUN_FIYATI));
    }

    public String sepetDugmesiMetni() {
        return metin(SEPET_DUGMESI);
    }

    public ProductDetailPage sepeteEkle() {
        tikla(SEPET_DUGMESI);
        gorunur(By.xpath("//button[normalize-space()='Remove']"));
        return this;
    }

    public InventoryPage urunlereDon() {
        tikla(URUNLERE_DON);
        return new InventoryPage(driver).yuklenmesiniBekle();
    }
}
