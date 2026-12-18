# Sauce Demo — ürün listesi (sıralama) ve ürün detay sayfası
Feature: Ürün listesi ve ürün detayı
  Giriş yapan kullanıcı ürünleri ada veya fiyata göre sıralayabilir ve bir ürünün detayına
  geçtiğinde listede gördüğü ad ve fiyatın aynısını görür.

  Background:
    Given "standard_user" kullanıcısı "secret_sauce" şifresiyle giriş yapmış

  Scenario Outline: Ürünler seçilen ölçüte göre sıralanır
    When ürünler "<secenek>" seçeneğine göre sıralanır
    Then ürünler <olcut> göre <yon> sırada listelenmeli
    And listedeki ilk ürün "<ilk_urun>" olmalı

    Examples:
      | secenek             | olcut  | yon    | ilk_urun                          |
      | Name (A to Z)       | ada    | artan  | Sauce Labs Backpack               |
      | Name (Z to A)       | ada    | azalan | Test.allTheThings() T-Shirt (Red) |
      | Price (low to high) | fiyata | artan  | Sauce Labs Onesie                 |
      | Price (high to low) | fiyata | azalan | Sauce Labs Fleece Jacket          |

  Scenario: Ürün detay sayfası listedeki ad ve fiyatı gösterir
    When "Sauce Labs Bolt T-Shirt" ürününün detay sayfası açılır
    Then detay sayfasında "Sauce Labs Bolt T-Shirt" adı ve listedeki fiyat görünmeli
    When ürün listesine geri dönülür
    Then "Products" başlıklı ürünler sayfası açılmalı
