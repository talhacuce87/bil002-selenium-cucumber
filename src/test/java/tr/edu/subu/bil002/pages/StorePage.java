package tr.edu.subu.bil002.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Oturum açıldıktan sonraki tüm sayfalarda bulunan üst çubuk: sayfa başlığı, sepet simgesi/rozeti ve
 * yan menü (çıkış). Ürün, sepet ve ödeme sayfaları bu sınıftan türer.
 */
public abstract class StorePage extends BasePage {

    private static final By SAYFA_BASLIGI = By.cssSelector("[data-test='title']");
    private static final By SEPET_SIMGESI = By.cssSelector("[data-test='shopping-cart-link']");
    private static final By SEPET_ROZETI = By.cssSelector("[data-test='shopping-cart-badge']");
    private static final By MENU_DUGMESI = By.id("react-burger-menu-btn");
    private static final By CIKIS_BAGLANTISI = By.id("logout_sidebar_link");

    protected StorePage(WebDriver driver) {
        super(driver);
    }

    public String sayfaBasligi() {
        return metin(SAYFA_BASLIGI);
    }

    /** Sepet rozetindeki sayı; sepet boşken rozet hiç gösterilmez ve 0 döner. */
    public int sepetSayisi() {
        return mevcutMu(SEPET_ROZETI) ? Integer.parseInt(metin(SEPET_ROZETI)) : 0;
    }

    /** Rozetin kaybolmasını bekler (sepet boşaldığında). */
    public boolean sepetRozetiKayboldu() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(SEPET_ROZETI));
    }

    public CartPage sepetiAc() {
        tikla(SEPET_SIMGESI);
        return new CartPage(driver).yuklenmesiniBekle();
    }

    /** Yan menü kayarak açıldığı için çıkış bağlantısının tıklanabilir olması beklenir. */
    public LoginPage cikisYap() {
        tikla(MENU_DUGMESI);
        tikla(CIKIS_BAGLANTISI);
        LoginPage giris = new LoginPage(driver);
        giris.girisFormuGorunuyorMu();
        return giris;
    }
}
