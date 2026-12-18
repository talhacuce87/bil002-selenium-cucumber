package tr.edu.subu.bil002.stepdefs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.subu.bil002.pages.InventoryPage;
import tr.edu.subu.bil002.pages.ProductDetailPage;
import tr.edu.subu.bil002.support.TestBaglami;

/** Ürün listesi sıralama ve ürün detay adımları. */
public class UrunAdimlari {

    private static final String LISTE_FIYATI = "listeFiyati";

    private final TestBaglami baglam;

    public UrunAdimlari(TestBaglami baglam) {
        this.baglam = baglam;
    }

    private InventoryPage urunler() {
        return new InventoryPage(baglam.surucu());
    }

    @When("ürünler {string} seçeneğine göre sıralanır")
    public void sirala(String secenek) {
        urunler().sirala(secenek);
    }

    @Then("ürünler {word} göre {word} sırada listelenmeli")
    public void siraliOlmali(String olcut, String yon) {
        boolean azalan = switch (yon) {
            case "artan" -> false;
            case "azalan" -> true;
            default -> throw new IllegalArgumentException("Bilinmeyen yön: " + yon);
        };
        switch (olcut) {
            case "ada" -> {
                // Sitenin kendi sıralamasıyla aynı: İngilizce yerel ayarına göre harf sırası
                Comparator<String> sira = Collator.getInstance(Locale.ENGLISH)::compare;
                siraKontrol(urunler().urunAdlari(), azalan ? sira.reversed() : sira);
            }
            case "fiyata" -> {
                Comparator<BigDecimal> sira = Comparator.naturalOrder();
                siraKontrol(urunler().urunFiyatlari(), azalan ? sira.reversed() : sira);
            }
            default -> throw new IllegalArgumentException("Bilinmeyen ölçüt: " + olcut);
        }
    }

    @Then("listedeki ilk ürün {string} olmalı")
    public void ilkUrun(String beklenen) {
        assertEquals(beklenen, urunler().urunAdlari().get(0));
    }

    @When("{string} ürününün detay sayfası açılır")
    public void detayAc(String urunAdi) {
        InventoryPage liste = urunler().yuklenmesiniBekle();
        baglam.not(LISTE_FIYATI, liste.urunFiyati(urunAdi));
        liste.urunDetayiniAc(urunAdi);
    }

    @Then("detay sayfasında {string} adı ve listedeki fiyat görünmeli")
    public void detayDogrula(String urunAdi) {
        ProductDetailPage detay = new ProductDetailPage(baglam.surucu()).yuklenmesiniBekle();
        BigDecimal listeFiyati = baglam.not(LISTE_FIYATI);
        assertEquals(urunAdi, detay.urunAdi());
        assertEquals(0, listeFiyati.compareTo(detay.urunFiyati()),
                "Liste fiyatı " + listeFiyati + ", detay fiyatı " + detay.urunFiyati());
    }

    @When("ürün listesine geri dönülür")
    public void listeyeDon() {
        new ProductDetailPage(baglam.surucu()).urunlereDon();
    }

    private static <T> void siraKontrol(List<T> gercek, Comparator<T> sira) {
        assertTrue(gercek.size() > 1, "Sıralamayı sınamak için en az iki ürün gerekir");
        List<T> beklenen = new ArrayList<>(gercek);
        beklenen.sort(sira);
        assertEquals(beklenen, gercek, "Liste beklenen sırada değil");
    }
}
