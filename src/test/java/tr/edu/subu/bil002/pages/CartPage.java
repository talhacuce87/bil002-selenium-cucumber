package tr.edu.subu.bil002.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Sepet sayfası (/cart.html): sepetteki ürünler, çıkarma, alışverişe devam ve ödemeye geçiş. */
public class CartPage extends StorePage {

    private static final By SEPET_SATIRI = By.cssSelector("[data-test='inventory-item']");
    private static final By URUN_ADI = By.cssSelector("[data-test='inventory-item-name']");
    private static final By ODEME_DUGMESI = By.id("checkout");
    private static final By ALISVERISE_DEVAM = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage yuklenmesiniBekle() {
        adresBekle("/cart.html");
        gorunur(ODEME_DUGMESI);
        return this;
    }

    /** Sepet boş olabileceği için görünürlük beklemeden mevcut satırlar okunur. */
    public List<String> urunAdlari() {
        return driver.findElements(SEPET_SATIRI).stream()
                .map(satir -> satir.findElement(URUN_ADI).getText().trim())
                .toList();
    }

    /** Ürünün satırındaki "Remove" düğmesine basar ve satırın sayfadan kalkmasını bekler. */
    public CartPage urunuCikar(String urunAdi) {
        By satir = By.xpath("//div[@data-test='inventory-item'][.//div[@data-test='inventory-item-name' and "
                + "normalize-space()=" + xpathMetni(urunAdi) + "]]");
        tikla(gorunur(satir).findElement(By.xpath(".//button[normalize-space()='Remove']")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(satir));
        return this;
    }

    public InventoryPage alisveriseDevamEt() {
        tikla(ALISVERISE_DEVAM);
        return new InventoryPage(driver).yuklenmesiniBekle();
    }

    public CheckoutInformationPage odemeyeGec() {
        tikla(ODEME_DUGMESI);
        return new CheckoutInformationPage(driver).yuklenmesiniBekle();
    }
}
