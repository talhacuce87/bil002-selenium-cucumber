package tr.edu.subu.bil002.stepdefs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.subu.bil002.pages.CartPage;
import tr.edu.subu.bil002.pages.CheckoutCompletePage;
import tr.edu.subu.bil002.pages.CheckoutInformationPage;
import tr.edu.subu.bil002.pages.CheckoutOverviewPage;
import tr.edu.subu.bil002.support.TestBaglami;

/** Ödeme adımları: teslimat bilgileri, sipariş özeti tutarları ve sipariş onayı. */
public class OdemeAdimlari {

    private final TestBaglami baglam;

    public OdemeAdimlari(TestBaglami baglam) {
        this.baglam = baglam;
    }

    private CheckoutInformationPage bilgiSayfasi() {
        return new CheckoutInformationPage(baglam.surucu());
    }

    private CheckoutOverviewPage ozet() {
        return new CheckoutOverviewPage(baglam.surucu()).yuklenmesiniBekle();
    }

    @When("ödeme adımına geçilir")
    public void odemeyeGec() {
        new CartPage(baglam.surucu()).yuklenmesiniBekle().odemeyeGec();
    }

    @When("teslimat bilgileri ad {string}, soyad {string}, posta kodu {string} olarak girilir")
    public void bilgileriGir(String ad, String soyad, String postaKodu) {
        bilgiSayfasi().yuklenmesiniBekle().bilgileriGirVeDevamEt(ad, soyad, postaKodu);
    }

    @When("sipariş tamamlanır")
    public void siparisiTamamla() {
        ozet().siparisiTamamla();
    }

    @When("sipariş özetinden vazgeçilir")
    public void vazgec() {
        ozet().vazgec();
    }

    @Then("sipariş özetinde {int} ürün listelenmeli")
    public void ozettekiUrunSayisi(int beklenen) {
        assertEquals(beklenen, ozet().urunAdlari().size());
    }

    @Then("ara toplam ürün fiyatlarının toplamına eşit olmalı")
    public void araToplamDogru() {
        CheckoutOverviewPage sayfa = ozet();
        BigDecimal fiyatToplami = sayfa.urunFiyatlari().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, fiyatToplami.compareTo(sayfa.araToplam()),
                "Fiyatlar toplamı " + fiyatToplami + ", ara toplam " + sayfa.araToplam());
    }

    @Then("genel toplam ara toplam ile verginin toplamına eşit olmalı")
    public void genelToplamDogru() {
        CheckoutOverviewPage sayfa = ozet();
        BigDecimal beklenen = sayfa.araToplam().add(sayfa.vergi());
        assertTrue(sayfa.vergi().signum() > 0, "Vergi pozitif olmalı: " + sayfa.vergi());
        assertEquals(0, beklenen.compareTo(sayfa.genelToplam()),
                "Ara toplam + vergi " + beklenen + ", genel toplam " + sayfa.genelToplam());
    }

    @Then("{string} onay mesajı görünmeli")
    public void onayMesaji(String mesaj) {
        assertEquals(mesaj, new CheckoutCompletePage(baglam.surucu()).yuklenmesiniBekle().onayMesaji());
    }

    @Then("ödeme formunda {string} hatası görünmeli")
    public void formHatasi(String mesaj) {
        assertEquals(mesaj, bilgiSayfasi().hataMesaji());
    }

    @Then("teslimat bilgileri sayfasında kalınmalı")
    public void bilgiSayfasindaKalmali() {
        assertTrue(bilgiSayfasi().bilgiSayfasindaMi(), "Adres: " + bilgiSayfasi().adres());
    }
}
