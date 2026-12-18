package tr.edu.subu.bil002.stepdefs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.subu.bil002.pages.CartPage;
import tr.edu.subu.bil002.pages.InventoryPage;
import tr.edu.subu.bil002.pages.ProductDetailPage;
import tr.edu.subu.bil002.support.TestBaglami;

/** Sepete ekleme/çıkarma ve sepet sayfası adımları. */
public class SepetAdimlari {

    private final TestBaglami baglam;

    public SepetAdimlari(TestBaglami baglam) {
        this.baglam = baglam;
    }

    private InventoryPage urunler() {
        return new InventoryPage(baglam.surucu());
    }

    private CartPage sepet() {
        return new CartPage(baglam.surucu());
    }

    @When("{string} ürünü sepete eklenir")
    public void sepeteEkle(String urunAdi) {
        urunler().yuklenmesiniBekle().sepeteEkle(urunAdi);
    }

    @When("{string} ürünü ürün listesinden geri alınır")
    public void listedenGeriAl(String urunAdi) {
        urunler().yuklenmesiniBekle().sepettenCikar(urunAdi);
    }

    @When("ürün detay sayfasından sepete eklenir")
    public void detaydanEkle() {
        new ProductDetailPage(baglam.surucu()).yuklenmesiniBekle().sepeteEkle();
    }

    @When("sepet açılır")
    public void sepetiAc() {
        urunler().sepetiAc();
    }

    @When("{string} ürünü sepetten çıkarılır")
    public void sepettenCikar(String urunAdi) {
        sepet().yuklenmesiniBekle().urunuCikar(urunAdi);
    }

    @Then("sepet rozetinde {int} görünmeli")
    public void rozet(int beklenen) {
        assertEquals(beklenen, urunler().sepetSayisi());
    }

    @Then("sepet rozeti görünmemeli")
    public void rozetYok() {
        assertTrue(urunler().sepetRozetiKayboldu(), "Sepet rozeti hâlâ görünüyor");
        assertEquals(0, urunler().sepetSayisi());
    }

    @Then("{string} ürününün düğmesi {string} olmalı")
    public void kartDugmesi(String urunAdi, String beklenen) {
        assertEquals(beklenen, urunler().yuklenmesiniBekle().kartDugmesiMetni(urunAdi));
    }

    @Then("sepette şu ürünler bulunmalı:")
    public void sepetIcerigi(List<String> beklenen) {
        assertEquals(beklenen, sepet().yuklenmesiniBekle().urunAdlari());
    }
}
