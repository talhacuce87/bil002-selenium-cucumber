# BIL 002 Dönem Projesi — Kısım 2: Selenium + Cucumber ile Web Otomasyonu

[![UI Testleri](https://github.com/talhacuce87/bil002-selenium-cucumber/actions/workflows/ui-testleri.yml/badge.svg?branch=main)](https://github.com/talhacuce87/bil002-selenium-cucumber/actions/workflows/ui-testleri.yml)

**Ders:** BIL 002 Yazılım Doğrulama ve Sınama, SUBÜ Bilgisayar Mühendisliği
**Öğrenci:** Talha Cüce
**Kısım 1 reposu (BankAccount API):** https://github.com/talhacuce87/bil002-bankaccount

## Test edilen uygulama

**[Sauce Demo (Swag Labs)](https://www.saucedemo.com)**: Sauce Labs'in UI otomasyonu için yayımladığı
demo e-ticaret sitesi. Neden bu site seçildi:

- Herkese açık ve kararlı; otomasyon için tasarlanmış ve elemanlarında `data-test` nitelikleri var.
- Gerçek hesap, CAPTCHA, 2FA ya da gerçek ödeme yok. Yalnızca sitenin verdiği demo kullanıcıları
  (`standard_user`, `locked_out_user`) ve demo şifresi (`secret_sauce`) kullanılır.
- Giriş, ürün listesi, ürün detayı, sepet ve çok adımlı ödeme gibi birbirine bağlı birçok sayfa var.
  Bu sayfalar uçtan uca (E2E) senaryolar yazmaya uygun.

## Test edilen akışlar

| Feature | Sayfalar | Senaryo | Pozitif / Negatif | Scenario Outline |
|---------|----------|:-------:|:-----------------:|:----------------:|
| [`giris.feature`](src/test/resources/features/giris.feature) | Giriş, ürün listesi, yan menü | 8 | 2 / 6 | ✔ (5 örnek) |
| [`urunler.feature`](src/test/resources/features/urunler.feature) | Ürün listesi, ürün detayı | 5 | 5 / 0 | ✔ (4 örnek) |
| [`sepet.feature`](src/test/resources/features/sepet.feature) | Ürün listesi, detay, sepet | 4 | 4 / 0 | — |
| [`odeme.feature`](src/test/resources/features/odeme.feature) | Sepet, teslimat bilgileri, sipariş özeti, onay | 5 | 2 / 3 | ✔ (3 örnek) |
| **Toplam** | **7 farklı sayfa** | **22** | **13 / 9** | **3 outline** |

Feature dosyalarındaki tablo satırlarının her biri ayrı bir senaryo olarak çalışır.

Öne çıkan doğrulamalar:

- Sıralama: dört seçeneğin her birinde listenin tamamı beklenen sırada mı? Ad sıralamasında harf
  sırası, fiyat sıralamasında sayısal sıra kontrol edilir.
- Detay sayfasındaki fiyat, listedeki fiyatla aynı mı?
- Sipariş özetinde ara toplam ürün fiyatlarının toplamına, genel toplam da ara toplam + vergiye eşit mi?
- Oturum açmadan ya da çıkış yaptıktan sonra `/inventory.html` adresine doğrudan gidilince erişim
  engelleniyor mu?
- Sepet sayfalar arasında gezinirken ve sipariş özetinden vazgeçildiğinde korunuyor mu?

## Kullanılan teknolojiler

- Java 17, Maven
- Selenium WebDriver 4.55. Sürücü, Selenium Manager tarafından kendiliğinden indirilir.
- Cucumber-JVM 7.34: `cucumber-java`, `cucumber-junit-platform-engine`, `cucumber-picocontainer`
- JUnit 5 (Platform Suite) koşucu olarak
- Chrome (varsayılan). Edge ve Firefox da desteklenir. CI'da headless çalışır.

## Proje yapısı

```
src/test/
├── java/tr/edu/subu/bil002/
│   ├── pages/        ← Page Object sınıfları
│   │   ├── BasePage.java                  ortak açık bekleme (WebDriverWait) yardımcıları
│   │   ├── StorePage.java                 oturum sonrası ortak üst çubuk: başlık, sepet rozeti, menü/çıkış
│   │   ├── LoginPage.java                 giriş formu ve hata mesajı
│   │   ├── InventoryPage.java             ürün listesi, sıralama, sepete ekle/çıkar
│   │   ├── ProductDetailPage.java         ürün detayı
│   │   ├── CartPage.java                  sepet
│   │   ├── CheckoutInformationPage.java   teslimat bilgileri formu
│   │   ├── CheckoutOverviewPage.java      sipariş özeti ve tutarlar
│   │   └── CheckoutCompletePage.java      sipariş onayı
│   ├── stepdefs/     ← Gherkin adım tanımları (yalnızca page metotlarını çağırır, locator yok)
│   ├── support/      ← sürücü fabrikası, senaryo bağlamı, @After kancası (ekran görüntüsü)
│   └── runner/CucumberTestRunner.java
└── resources/features/   ← giris, urunler, sepet, odeme .feature dosyaları
```

## Çalıştırma

```bash
mvn test                                   # Chrome, headless (varsayılan)
mvn test -Dheadless=false                  # tarayıcıyı görerek çalıştır
mvn test -Dbrowser=edge                    # Edge ile (firefox da olur)
mvn test -Dcucumber.filter.tags="not @wip" # etiket filtresi örneği
```

Gereken tek şey Java 17, Maven ve kurulu bir tarayıcı. Sürücüyü elle indirmeye gerek yok.

## Raporlar

| Rapor | Konum |
|-------|-------|
| Cucumber HTML raporu | `target/cucumber-report/cucumber.html` (her çalıştırmada üretilir) |
| Örnek rapor (repoda) | [`docs/rapor/cucumber.html`](docs/rapor/cucumber.html) |
| JSON raporu | `target/cucumber-report/cucumber.json` |
| Başarısız senaryo ekran görüntüleri | `target/ekran-goruntuleri/`. Ayrıca HTML raporuna da eklenir. |

GitHub Actions ([`ui-testleri.yml`](.github/workflows/ui-testleri.yml)) her push'ta testleri headless
Chrome ile çalıştırır. Cucumber raporunu artifact olarak yükler; başarısızlık olursa ekran
görüntülerini de yükler.

## Bekleme stratejisi

- Projede `Thread.sleep` ve örtük bekleme (implicit wait) **yoktur**.
- Tüm beklemeler `BasePage` içindeki `WebDriverWait` (10 sn) + `ExpectedConditions` yardımcılarıyla
  yapılır: `visibilityOfElementLocated`, `elementToBeClickable`, `urlContains`,
  `textToBePresentInElementLocated`, `invisibilityOfElementLocated`, `stalenessOf`.
- Ayrıntılar ve karşılaşılan sorunlar: [docs/KISIM2_RAPOR.md](docs/KISIM2_RAPOR.md).

## Kurallar

- Siteye yük bindirilmez: 22 senaryo, her biri tek tarayıcı oturumu.
- Yalnızca sitenin herkese açık demo hesapları kullanılır.
