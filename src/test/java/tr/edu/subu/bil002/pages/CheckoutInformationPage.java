package tr.edu.subu.bil002.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Ödeme 1. adım (/checkout-step-one.html): teslimat bilgileri formu. */
public class CheckoutInformationPage extends StorePage {

    private static final By AD = By.id("first-name");
    private static final By SOYAD = By.id("last-name");
    private static final By POSTA_KODU = By.id("postal-code");
    private static final By DEVAM = By.id("continue");
    private static final By HATA_MESAJI = By.cssSelector("[data-test='error']");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutInformationPage yuklenmesiniBekle() {
        adresBekle("/checkout-step-one.html");
        gorunur(AD);
        return this;
    }

    public void bilgileriGirVeDevamEt(String ad, String soyad, String postaKodu) {
        yaz(AD, ad);
        yaz(SOYAD, soyad);
        yaz(POSTA_KODU, postaKodu);
        tikla(DEVAM);
    }

    public CheckoutOverviewPage ozeteGec(String ad, String soyad, String postaKodu) {
        bilgileriGirVeDevamEt(ad, soyad, postaKodu);
        return new CheckoutOverviewPage(driver).yuklenmesiniBekle();
    }

    public String hataMesaji() {
        return metin(HATA_MESAJI);
    }

    public boolean bilgiSayfasindaMi() {
        return adres().contains("/checkout-step-one.html") && gorunur(DEVAM).isDisplayed();
    }
}
