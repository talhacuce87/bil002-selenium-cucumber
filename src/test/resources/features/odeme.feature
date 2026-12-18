# Sauce Demo — ödeme akışı (sepet → teslimat bilgileri → sipariş özeti → onay)
Feature: Ödeme
  Sepetteki ürünler için teslimat bilgileri girilerek sipariş verilir. Eksik bilgiyle ödemeye devam
  edilemez. Sipariş özetindeki tutarlar ürün fiyatlarıyla tutarlı olmalıdır.

  Background:
    Given "standard_user" kullanıcısı "secret_sauce" şifresiyle giriş yapmış
    And "Sauce Labs Backpack" ürünü sepete eklenir
    And "Sauce Labs Bike Light" ürünü sepete eklenir
    And sepet açılır
    And ödeme adımına geçilir

  Scenario: Geçerli teslimat bilgileriyle sipariş tamamlanır
    When teslimat bilgileri ad "Ayşe", soyad "Yılmaz", posta kodu "54050" olarak girilir
    Then sipariş özetinde 2 ürün listelenmeli
    And ara toplam ürün fiyatlarının toplamına eşit olmalı
    And genel toplam ara toplam ile verginin toplamına eşit olmalı
    When sipariş tamamlanır
    Then "Thank you for your order!" onay mesajı görünmeli
    And sepet rozeti görünmemeli

  Scenario Outline: Eksik teslimat bilgisiyle ödemeye devam edilemez
    When teslimat bilgileri ad "<ad>", soyad "<soyad>", posta kodu "<posta>" olarak girilir
    Then ödeme formunda "<mesaj>" hatası görünmeli
    And teslimat bilgileri sayfasında kalınmalı

    Examples:
      | ad   | soyad  | posta | mesaj                          |
      |      | Yılmaz | 54050 | Error: First Name is required  |
      | Ayşe |        | 54050 | Error: Last Name is required   |
      | Ayşe | Yılmaz |       | Error: Postal Code is required |

  Scenario: Sipariş özetinden vazgeçilince sepet korunur
    When teslimat bilgileri ad "Ayşe", soyad "Yılmaz", posta kodu "54050" olarak girilir
    And sipariş özetinden vazgeçilir
    Then "Products" başlıklı ürünler sayfası açılmalı
    And sepet rozetinde 2 görünmeli
