package tr.edu.subu.bil002.stepdefs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.subu.bil002.pages.InventoryPage;
import tr.edu.subu.bil002.pages.LoginPage;
import tr.edu.subu.bil002.support.TestBaglami;

/** Giriş, çıkış ve oturum adımları. Adımlar yalnızca sayfa nesnelerinin metotlarını çağırır. */
public class GirisAdimlari {

    private final TestBaglami baglam;

    public GirisAdimlari(TestBaglami baglam) {
        this.baglam = baglam;
    }

    private LoginPage girisSayfasi() {
        return new LoginPage(baglam.surucu());
    }

    @Given("Sauce Demo giriş sayfası açık")
    public void girisSayfasiAcik() {
        girisSayfasi().ac();
    }

    @Given("{string} kullanıcısı {string} şifresiyle giriş yapmış")
    public void girisYapmis(String kullanici, String sifre) {
        girisSayfasi().ac().basariylaGirisYap(kullanici, sifre);
    }

    @When("{string} kullanıcısı {string} şifresiyle giriş yapar")
    public void girisYapar(String kullanici, String sifre) {
        girisSayfasi().girisYap(kullanici, sifre);
    }

    @When("kullanıcı oturum açmadan {string} adresine gitmeye çalışır")
    public void oturumsuzGit(String yol) {
        girisSayfasi().dogrudanGit(yol);
    }

    @When("kullanıcı menüden çıkış yapar")
    public void cikisYapar() {
        new InventoryPage(baglam.surucu()).cikisYap();
    }

    @Then("{string} başlıklı ürünler sayfası açılmalı")
    public void urunlerSayfasiAcilmali(String baslik) {
        InventoryPage urunler = new InventoryPage(baglam.surucu()).yuklenmesiniBekle();
        assertEquals(baslik, urunler.sayfaBasligi());
        assertTrue(urunler.adres().endsWith("/inventory.html"), "Adres: " + urunler.adres());
    }

    @Then("sayfada {int} ürün listelenmeli")
    public void urunSayisi(int beklenen) {
        assertEquals(beklenen, new InventoryPage(baglam.surucu()).urunAdlari().size());
    }

    @Then("giriş sayfasında {string} hatası görünmeli")
    public void girisHatasi(String mesaj) {
        assertEquals(mesaj, girisSayfasi().hataMesaji());
    }

    @Then("kullanıcı giriş sayfasında olmalı")
    public void girisSayfasindaOlmali() {
        LoginPage giris = girisSayfasi();
        assertTrue(giris.girisFormuGorunuyorMu(), "Giriş formu görünmüyor");
        assertFalse(giris.adres().contains("/inventory.html"), "Ürün sayfasına geçilmemeliydi: " + giris.adres());
    }
}
