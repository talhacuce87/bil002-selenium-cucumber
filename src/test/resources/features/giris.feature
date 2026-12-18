# Sauce Demo — giriş ve oturum akışı (giriş sayfası + ürün sayfası + yan menü)
Feature: Giriş ve oturum yönetimi
  Mağaza ürünleri yalnızca sitenin verdiği demo kullanıcılarından biriyle oturum açıldığında gösterir.
  Hatalı ya da eksik bilgide kullanıcı giriş sayfasında kalır ve nedenini açıklayan bir hata görür.

  Background:
    Given Sauce Demo giriş sayfası açık

  Scenario: Standart kullanıcı giriş yapar ve ürün listesini görür
    When "standard_user" kullanıcısı "secret_sauce" şifresiyle giriş yapar
    Then "Products" başlıklı ürünler sayfası açılmalı
    And sayfada 6 ürün listelenmeli

  Scenario Outline: Hatalı veya eksik giriş bilgileri reddedilir
    When "<kullanici>" kullanıcısı "<sifre>" şifresiyle giriş yapar
    Then giriş sayfasında "<mesaj>" hatası görünmeli
    And kullanıcı giriş sayfasında olmalı

    Examples:
      | kullanici       | sifre         | mesaj                                                                     |
      | locked_out_user | secret_sauce  | Epic sadface: Sorry, this user has been locked out.                       |
      | standard_user   | yanlis_sifre  | Epic sadface: Username and password do not match any user in this service |
      | subu_ogrenci    | secret_sauce  | Epic sadface: Username and password do not match any user in this service |
      |                 | secret_sauce  | Epic sadface: Username is required                                        |
      | standard_user   |               | Epic sadface: Password is required                                        |

  Scenario: Oturum açmadan ürün sayfasına doğrudan erişilemez
    When kullanıcı oturum açmadan "/inventory.html" adresine gitmeye çalışır
    Then giriş sayfasında "Epic sadface: You can only access '/inventory.html' when you are logged in." hatası görünmeli
    And kullanıcı giriş sayfasında olmalı

  Scenario: Çıkış yapan kullanıcı ürün sayfasına geri dönemez
    Given "standard_user" kullanıcısı "secret_sauce" şifresiyle giriş yapmış
    When kullanıcı menüden çıkış yapar
    Then kullanıcı giriş sayfasında olmalı
    When kullanıcı oturum açmadan "/inventory.html" adresine gitmeye çalışır
    Then giriş sayfasında "Epic sadface: You can only access '/inventory.html' when you are logged in." hatası görünmeli
