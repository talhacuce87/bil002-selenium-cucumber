# Sauce Demo — alışveriş sepeti (ürün listesi + detay + sepet sayfası)
Feature: Alışveriş sepeti
  Kullanıcı ürünleri listeden veya detay sayfasından sepete ekleyip çıkarabilir. Sepet simgesindeki
  rozet sepetteki ürün sayısını gösterir; sepet sayfalar arasında gezinirken korunur.

  Background:
    Given "standard_user" kullanıcısı "secret_sauce" şifresiyle giriş yapmış

  Scenario: Seçilen ürünler sepete eklenir ve sepet sayfasında listelenir
    When "Sauce Labs Backpack" ürünü sepete eklenir
    And "Sauce Labs Fleece Jacket" ürünü sepete eklenir
    Then sepet rozetinde 2 görünmeli
    When sepet açılır
    Then sepette şu ürünler bulunmalı:
      | Sauce Labs Backpack      |
      | Sauce Labs Fleece Jacket |

  Scenario: Sepet sayfasında çıkarılan ürün listeden ve rozetten düşer
    When "Sauce Labs Backpack" ürünü sepete eklenir
    And "Sauce Labs Bike Light" ürünü sepete eklenir
    And sepet açılır
    And "Sauce Labs Backpack" ürünü sepetten çıkarılır
    Then sepette şu ürünler bulunmalı:
      | Sauce Labs Bike Light |
    And sepet rozetinde 1 görünmeli

  Scenario: Ürün listesinden geri alınan ürün sepeti boşaltır
    When "Sauce Labs Onesie" ürünü sepete eklenir
    And "Sauce Labs Onesie" ürünü ürün listesinden geri alınır
    Then sepet rozeti görünmemeli
    And "Sauce Labs Onesie" ürününün düğmesi "Add to cart" olmalı

  Scenario: Detay sayfasından eklenen ürün sepette korunur
    When "Sauce Labs Bolt T-Shirt" ürününün detay sayfası açılır
    And ürün detay sayfasından sepete eklenir
    And ürün listesine geri dönülür
    Then "Sauce Labs Bolt T-Shirt" ürününün düğmesi "Remove" olmalı
    And sepet rozetinde 1 görünmeli
    When sepet açılır
    Then sepette şu ürünler bulunmalı:
      | Sauce Labs Bolt T-Shirt |
