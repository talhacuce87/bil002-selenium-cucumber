package tr.edu.subu.bil002.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import tr.edu.subu.bil002.support.Ayarlar;

/** Giriş sayfası: kullanıcı adı, şifre, giriş düğmesi ve hata kutusu. */
public class LoginPage extends BasePage {

    private static final By KULLANICI_ADI = By.id("user-name");
    private static final By SIFRE = By.id("password");
    private static final By GIRIS_DUGMESI = By.id("login-button");
    private static final By HATA_MESAJI = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage ac() {
        driver.get(Ayarlar.temelAdres() + "/");
        gorunur(GIRIS_DUGMESI);
        return this;
    }

    /** Oturum açmadan uygulamanın içindeki bir adrese gitmeyi dener (örn. "/inventory.html"). */
    public LoginPage dogrudanGit(String yol) {
        driver.get(Ayarlar.temelAdres() + yol);
        return this;
    }

    public void girisYap(String kullanici, String sifre) {
        yaz(KULLANICI_ADI, kullanici);
        yaz(SIFRE, sifre);
        tikla(GIRIS_DUGMESI);
    }

    public InventoryPage basariylaGirisYap(String kullanici, String sifre) {
        girisYap(kullanici, sifre);
        return new InventoryPage(driver).yuklenmesiniBekle();
    }

    public String hataMesaji() {
        return metin(HATA_MESAJI);
    }

    public boolean girisFormuGorunuyorMu() {
        return gorunur(GIRIS_DUGMESI).isDisplayed() && gorunur(KULLANICI_ADI).isDisplayed();
    }
}
