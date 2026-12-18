# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

**Repo:** https://github.com/talhacuce87/bil002-selenium-cucumber
**Yığın:** Java 17, Maven, Selenium WebDriver 4.55, Cucumber-JVM 7.34 (JUnit 5 Platform), Chrome (headless)

### K2.1 Seçilen Uygulama
- **Site / uygulama:** [Sauce Demo (Swag Labs)](https://www.saucedemo.com). Sauce Labs'in UI otomasyonu
  için yayımladığı demo e-ticaret sitesi.
- **Neden seçildi:**
  - Herkese açık ve kararlı; elemanlarında `data-test` nitelikleri var, bu da kırılmayan locator
    yazmayı kolaylaştırıyor.
  - CAPTCHA, 2FA ya da gerçek ödeme yok. Yalnızca sitenin verdiği demo kullanıcıları
    (`standard_user`, `locked_out_user`) kullanılıyor.
  - Giriş → liste → detay → sepet → 3 adımlı ödeme zinciri, birbirine bağlı sayfalarda uçtan uca
    senaryo yazmaya uygun.
- **Test edilen akışlar (7 sayfa, 4 işlev):**
  1. Giriş ve oturum (giriş sayfası, yan menüden çıkış, oturumsuz erişim engeli)
  2. Ürün listesi ve detay (4 sıralama seçeneği, detay sayfasında ad ve fiyat tutarlılığı)
  3. Sepet (listeden ve detaydan ekleme, çıkarma, rozet sayısı, sayfalar arasında korunma)
  4. Ödeme (teslimat bilgileri formu, sipariş özeti tutarları, sipariş onayı, vazgeçme)

### K2.2 Senaryo Tablosu

Senaryo sayıları `Examples` satırları dahil, yani çalışan senaryo sayısıdır.

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|-----------------|:--------------:|:---------------:|:-----------------:|---------------|
| `giris.feature` | 8 | 2 / 6 | ✔ (5 örnek) | Geçerli giriş (6 ürün listelenir); kilitli kullanıcı, yanlış şifre, bilinmeyen kullanıcı, boş ad, boş şifre (outline); oturumsuz `/inventory.html` erişimi; çıkıştan sonra erişimin engellenmesi |
| `urunler.feature` | 5 | 5 / 0 | ✔ (4 örnek) | Ad A→Z, Z→A, fiyat artan/azalan sıralamada listenin tamamının sırası ve ilk ürün (outline); detay sayfasında ad ve fiyatın listedekiyle aynı olması, listeye dönüş |
| `sepet.feature` | 4 | 4 / 0 | — | İki ürün ekleme → rozet 2, sepet içeriği (DataTable); sepet sayfasında çıkarma → rozet 1; listeden geri alma → rozet kaybolur, düğme "Add to cart"; detaydan ekleme → sepette ve listede korunur |
| `odeme.feature` | 5 | 2 / 3 | ✔ (3 örnek) | Sipariş tamamlama: ara toplam = fiyatlar toplamı, genel toplam = ara toplam + vergi, onay mesajı, sepet boşalır; ad/soyad/posta kodu eksikken hata ve sayfada kalma (outline); özetten vazgeçince sepet korunur |
| **Toplam** | **22** | **13 / 9** | **3 outline** | 4 feature, 148 adım |

Örnek senaryo:

```gherkin
Scenario: Geçerli teslimat bilgileriyle sipariş tamamlanır
  When teslimat bilgileri ad "Ayşe", soyad "Yılmaz", posta kodu "54050" olarak girilir
  Then sipariş özetinde 2 ürün listelenmeli
  And ara toplam ürün fiyatlarının toplamına eşit olmalı
  And genel toplam ara toplam ile verginin toplamına eşit olmalı
  When sipariş tamamlanır
  Then "Thank you for your order!" onay mesajı görünmeli
  And sepet rozeti görünmemeli
```

### K2.3 Page Object Model Yapısı

Adım tanımlarında (`stepdefs/`) hiç locator ya da `driver.findElement` çağrısı yok; adımlar yalnızca
page metotlarını çağırır. Senaryo içi durum (sürücü ve listede okunan fiyat gibi notlar) PicoContainer
ile enjekte edilen `TestBaglami` nesnesinde tutulur.

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|-------------|----------------------------------|
| `BasePage` | Tüm sayfaların tabanı: `WebDriverWait` ve ortak bekleme/tıklama/yazma yardımcıları, tutar ayrıştırma |
| `StorePage` | Oturum sonrası tüm sayfalardaki üst çubuk: sayfa başlığı, sepet simgesi/rozeti, yan menüden çıkış |
| `LoginPage` | Giriş sayfası: kullanıcı adı, şifre, giriş düğmesi, hata kutusu; oturumsuz doğrudan adres açma |
| `InventoryPage` | Ürün listesi: ürün adları/fiyatları, sıralama kutusu, karttan sepete ekle/çıkar, detaya geçiş |
| `ProductDetailPage` | Ürün detayı: ad, fiyat, sepete ekle düğmesi, "Back to products" |
| `CartPage` | Sepet: satırlar, satırdan çıkarma, alışverişe devam, ödemeye geçiş |
| `CheckoutInformationPage` | Ödeme 1. adım: ad/soyad/posta kodu formu, hata mesajı |
| `CheckoutOverviewPage` | Ödeme 2. adım: ürünler, ara toplam, vergi, genel toplam, tamamla/vazgeç |
| `CheckoutCompletePage` | Sipariş onayı: onay başlığı, ürünlere dönüş |

Destek sınıfları:

| Sınıf | Görevi |
|-------|--------|
| `SurucuFabrikasi` | Chrome, Edge ve Firefox sürücüsünü oluşturur; headless açılıp kapatılabilir |
| `Ayarlar` | `-Dbrowser`, `-Dheadless` ve `-DbaseUrl` değerlerini okur |
| `Kancalar` | `@After` kancası: senaryo başarısızsa ekran görüntüsü alır, ardından tarayıcıyı kapatır |
| `CucumberTestRunner` | `@Suite` + `@SelectClasspathResource("features")` ile feature'ları çalıştırır |

### K2.4 Bekleme (Wait) Stratejisi
(Nerede `WebDriverWait` / `ExpectedConditions` kullanıldı?)

Projede **hiç `Thread.sleep` ve örtük bekleme yoktur**. `BasePage`, 10 saniyelik tek bir
`WebDriverWait` oluşturur. Tüm etkileşimler bu beklemenin üzerinden geçer:

| Koşul (`ExpectedConditions`) | Nerede |
|------------------------------|--------|
| `visibilityOfElementLocated` / `visibilityOfAllElementsLocatedBy` | Her okuma (`metin()`, `urunAdlari()`) ve sayfa yüklendi kontrolü |
| `elementToBeClickable` | Her tıklama. Yan menü kayarak açıldığı için "Logout" bağlantısı tıklanabilir olana kadar beklenir. |
| `urlContains` | Sayfa geçişlerinde (`/inventory.html`, `/cart.html`, `/checkout-step-two.html` …) |
| `textToBePresentInElementLocated` | Sıralama seçildikten sonra etkin seçeneğin güncellenmesi |
| `invisibilityOfElementLocated` | Sepetten çıkarılan satırın kalkması, sepet rozetinin kaybolması |
| `stalenessOf` | Ürün listesinden detaya geçerken eski DOM'un gerçekten kaldırılması |
| Özel koşul: düğme metni "Remove" olana kadar görünür bekle | Sepete ekleme işleminin tamamlandığının işareti; rozet ancak bundan sonra okunur |

Her page sınıfının `yuklenmesiniBekle()` metodu, adresle birlikte **yalnızca o sayfada bulunan** bir
öğeyi bekler: liste için sıralama kutusu, detay için "Back to products", sepet için "Checkout".

### K2.5 Karşılaşılan Sorunlar ve Çözümler
(Kırılgan locator, dinamik içerik, zamanlama vb.)

| Sorun | Belirti | Çözüm |
|-------|---------|-------|
| **SPA'da adres içerikten önce değişiyor** | Detay senaryosu bir kez "expected Bolt T-Shirt but was Backpack" ile düştü. Ekran görüntüsünde doğru sayfa açıktı. `urlContains` hemen geçti, ama okuma, henüz kaldırılmamış listedeki ilk ürünün adını aldı. | Tıklanan başlık için `stalenessOf` beklendi. Her sayfanın yükleme kontrolü, o sayfaya özgü bir öğeyi bekleyecek şekilde değiştirildi. Sonraki tüm koşular kararlı geçti. |
| **Aynı `data-test` değerleri iki sayfada var** | `inventory-item-name` hem listede hem detayda kullanılıyor, bu da yanlış öğenin okunmasına açık. | Detay sayfasında sayfaya özgü `.inventory_details_name` ve `.inventory_details_price` seçildi. Listede ürün kartı, ad metnine göre XPath ile bulunup düğme kartın içinden arandı. Sıra numarası gibi kırılgan konumlar kullanılmadı. |
| **Chrome'un "şifreniz sızdırıldı" penceresi** | `secret_sauce` sızıntı listelerinde yer aldığı için yeni Chrome sürümleri girişten sonra tıklamaları engelleyen bir pencere açabiliyor. | `SurucuFabrikasi` içinde şifre yöneticisi ve sızıntı denetimi kapatıldı (`prefs`, `--disable-features=PasswordLeakDetection`), gizli pencere kullanıldı. |
| **Sepet rozeti boşken yok** | Sepet boşken rozet DOM'da hiç bulunmuyor; doğrudan okuma `NoSuchElementException` verir. | `sepetSayisi()` önce varlığını kontrol edip 0 döner. "Rozet görünmemeli" adımı ise `invisibilityOfElementLocated` ile bekler. |
| **Boş alan senaryoları** | Outline'daki boş hücre `""` olarak geliyor. | `yaz()` alanı temizler, boş metinde hiçbir şey yazmaz. Böylece "Username is required" gibi doğrulamalar gerçekten boş alanla sınanır. |
| **Türkçe karakterli konsol çıktısı** | Windows'ta Cucumber `pretty` çıktısı bozuk karakterlerle görünüyordu. | Surefire `argLine` ile JVM çıktı kodlaması UTF-8'e ayarlandı. |
| **Senaryoların birbirini etkilemesi** | Sepet durumu tarayıcı belleğinde (localStorage) tutuluyor. | Her senaryo yeni bir tarayıcı oturumu (gizli pencere) açar ve `@After`'da kapatır. Senaryolar sıradan bağımsızdır. |

Başarısız senaryo anında `@After` kancasının aldığı ekran görüntüsü (yukarıdaki ilk sorun):

![Başarısız senaryoda alınan ekran görüntüsü](img/hata-aninda-ekran-goruntusu.png)

### K2.6 Çalıştırma Sonucu
(`mvn test` çıktısı veya Cucumber HTML raporu ekran görüntüsü)

```text
22 scenarios (22 passed)
148 steps (148 passed)
0m 41.856s
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

- Tam çıktı: [docs/mvn-test-cikti.txt](mvn-test-cikti.txt)
- HTML raporu: [docs/rapor/cucumber.html](rapor/cucumber.html)
- Aynı testler GitHub Actions'ta (headless Chrome, Ubuntu) her push'ta çalışır; rapor artifact
  olarak yüklenir.

![Cucumber HTML raporu: 22/22 senaryo geçti](img/cucumber-rapor.png)
