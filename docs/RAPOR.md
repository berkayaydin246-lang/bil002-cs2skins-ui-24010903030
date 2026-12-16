# BIL 002 Kısım 2 — ProSettings.net CS2 arayüz testleri raporu

| Bilgi | Değer |
| --- | --- |
| Öğrenci | Kemal Berkay Aydın · 24010903030 |
| Tarih | 16 Aralık 2026 |
| Kısım 1 reposu | [https://github.com/berkayaydin246-lang/bil002-bankaccount-24010903030](https://github.com/berkayaydin246-lang/bil002-bankaccount-24010903030) |
| Kısım 2 reposu | [https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030) |

## K2.1 Seçilen uygulama

**Site:** [prosettings.net](https://prosettings.net/lists/cs2/). CS2 profesyonel oyuncularının fare, görüntü ve ekipman ayarlarını yayımlayan, giriş gerektirmeyen bir site.

**Neden seçildi:**

- Gerçek bir CS2 sitesi. Giriş, ödeme veya CAPTCHA istemiyor.
- Aynı ayarlar hem listede hem oyuncu detayında gösteriliyor. İki sayfa birbirine karşı doğrulanabiliyor.
- Değerler matematiksel olarak bağlı. Beklenen sonuç sayfadaki güncel değerlerden hesaplanıyor, oyuncu ayarını değiştirdiğinde test eskimiyor.
- Proje yazılmadan önce akışlar GitHub Actions üzerinde denendi ve çalıştı. [Ön kontrol](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/runs/49855549625)

**Test edilen akışlar:** Oyuncu listesi, listeden oyuncu detayına geçiş, listeden takım sayfasına geçiş ve olmayan oyuncu sayfası.

**Kullanım koşulları:** Sitede yasal bilgi ve gizlilik sayfaları var, ayrı bir kullanım şartları sayfası bulunamadı. Okunan sayfalarda otomasyonu yasaklayan bir madde görülmedi. Açık bir izin de yok ve yasak bulunmaması kesin izin sayılmaz. Bu nedenle testler salt okunur, sıralı ve düşük hacimlidir. Bir tam koşu testlerin kendisinden 17 sayfa yüklemesi üretir.

## K2.2 Senaryo tablosu

| Feature dosyası | Senaryo sayısı | Pozitif / negatif | Scenario Outline? | Kısa açıklama |
| --- | --- | --- | --- | --- |
| [oyuncu_katalogu.feature](../src/test/resources/features/oyuncu_katalogu.feature) | 4 (4 çalıştırma) | 3 / 1 | Hayır | Liste, takım kadrosu, olmayan oyuncu, oyuncu detayına geçiş |
| [oyuncu_ayarlari.feature](../src/test/resources/features/oyuncu_ayarlari.feature) | 3 (9 çalıştırma) | 3 / 0 | Evet, 3 adet | eDPI formülü, en-boy oranı, liste ile detay tutarlılığı |
| **Toplam** | **7 (13 çalıştırma)** | **6 / 1** | **3** | |

| Vaka | Girdi ve işlem | Doğrulanan davranış | Sonuç |
| --- | --- | --- | --- |
| PS-01 | Oyuncu listesini aç | Her satırda bir oyuncu adı ve benzersiz bir detay bağlantısı var | Geçti |
| PS-02 | Listenin 1. oyuncusunun takımına tıkla | Takım sayfası listedeki takıma ait ve CS2 kadrosunda o oyuncu var | Geçti |
| PS-03 | Olmayan bir oyuncu sayfasını aç (negatif) | HTTP 404, "404" başlığı ve hiçbir ayar gösterilmemesi | Geçti |
| PS-04 | Listenin 1. oyuncusuna tıkla | Açılan detayın adı ve adresi seçilen oyuncuya ait | Geçti |
| PS-05A–C | ZywOo, b1t, kscerato | eDPI = DPI × hassasiyet | 3/3 geçti |
| PS-06A–D | NiKo, ropz, w0nderful, Jimpphat | En-boy oranı = genişlik ÷ yükseklik (en çok %1 fark) | 4/4 geçti |
| PS-07A–B | Listenin 1. ve 20. oyuncusu | DPI, hassasiyet ve eDPI listede ve detayda aynı | 2/2 geçti |

Oyuncu adları yalnız hangi sayfanın açılacağını belirler. DPI, eDPI ve çözünürlük değerleri testlerde yazılı değildir. Son yerel koşuda okunan değerlerden örnekler:

| Vaka | Sayfadan okunan | Java'da hesaplanan | Sayfada gösterilen |
| --- | --- | --- | --- |
| PS-05B, b1t | 800 DPI, 0.825 hassasiyet | 660.00 | 660.00 |
| PS-05C, kscerato | 800 DPI, 1.337 hassasiyet | 1069.6 | 1069.6 |
| PS-06C, w0nderful | 1280x1024 | 1,25 | 5:4 |
| PS-06D, Jimpphat | 1680x1050 | 1,60 | 16:10 |

Adım metodu, Page Object ve locator düzeyindeki eşleştirme [test tasarımında](TEST_TASARIMI.md).

## K2.3 Page Object Model yapısı

| Sınıf | Sorumluluğu |
| --- | --- |
| [Cs2PlayersPage](../src/test/java/tr/edu/sakarya/bil002/cs2skins/pages/Cs2PlayersPage.java) | Oyuncu listesi: satırlar, oyuncu ve takım bağlantıları, DPI, Sens ve eDPI sütunları |
| [PlayerDetailPage](../src/test/java/tr/edu/sakarya/bil002/cs2skins/pages/PlayerDetailPage.java) | Oyuncu detayı: ad, fare ve görüntü ayarları, bulunamayan sayfa durumu |
| [TeamPage](../src/test/java/tr/edu/sakarya/bil002/cs2skins/pages/TeamPage.java) | Takım adı ve CS2 kadrosu |
| [Page](../src/test/java/tr/edu/sakarya/bil002/cs2skins/pages/Page.java) | Ortak bekleme, gezinme, tıklama ve başlık okuma (soyut sınıf) |

Adım tanımları [PlayerSteps](../src/test/java/tr/edu/sakarya/bil002/cs2skins/stepdefs/PlayerSteps.java) sınıfındadır ve locator içermez. Hesaplamalar Selenium'dan bağımsız [MouseSettings](../src/test/java/tr/edu/sakarya/bil002/cs2skins/support/MouseSettings.java) ve [DisplaySettings](../src/test/java/tr/edu/sakarya/bil002/cs2skins/support/DisplaySettings.java) kayıtlarında yapılır. `BrowserHooks` her çalıştırma için yeni bir Firefox açar, hata olursa ekran görüntüsü alır ve tarayıcıyı her durumda kapatır.

Kullanılan sürümler: Java 17, Selenium 4.54.0, Cucumber-JVM 7.33.0, JUnit 5.14.3.

## K2.4 Bekleme stratejisi

Bütün beklemeler `Page.until` metodundaki 20 saniyelik `WebDriverWait` ile yapılır. `Thread.sleep` ve otomatik test tekrarı yoktur.

| Durum | Beklenen koşul |
| --- | --- |
| Liste açılışı | Tabloda en az bir satır bulunması |
| Tıklama | `elementToBeClickable`. Bağlantı ekran ortasına alınır ve gerçek WebDriver tıklaması yapılır. |
| Sayfa geçişi | `urlToBe` ile hedef adres, ardından görünür `h1` |
| Ayar okuma | İlgili satırın görünür olması. DOM yenilenirse öğe aynı bekleme içinde yeniden bulunur. |

## K2.5 Karşılaşılan sorunlar ve çözümler

| Sorun | Gözlem | Çözüm |
| --- | --- | --- |
| İlk site kararsızdı | xspect.gg ile yapılan iki tam koşunun ikisi de 6/9 ile bitti. Sitenin 500 sayfası ve bir ön kontrolde HTTP 403 görüldü. Koleksiyon bağlantısı vakası (REL-03) hiç geçmedi ve **kök nedeni bulunamadı**. | Site değiştirildi. Eski kod ve kanıtlar Git geçmişinde [a04a764](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/tree/a04a7641c217cd534da80bd86fc8d504b6c8c320) commit'inde. |
| Tablo araması CI'da engellendi | Arama yerelde çalıştı. GitHub Actions'ta aramanın çağırdığı `/wp-json/pro/v1/pro-list/` HTTP 403 döndürdü. [Koşu](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/runs/49850121309) | Engel aşılmaya çalışılmadı. Arama kapsamdan çıkarıldı, yerine takım kadrosu ve olmayan oyuncu senaryoları eklendi. |
| Engel koşuyu yeşil gösterebiliyordu | Eski kod 403 görünce testi yalnız atlıyordu ve Maven başarılı bitiyordu. | Engeli ilk gören vaka artık hata veriyor. CI ayrıca 13 vakanın tamamlandığını denetliyor. |
| Yavaş sayfa yüklemesi | İkinci yerel koşuda PS-07A, 25 saniyelik sayfa yükleme sınırına takıldı (12/13). O sırada makinede başka işler de çalışıyordu. | Sayfa yükleme sınırı 60 saniyeye çıkarıldı. Doğrulamalar ve açık beklemeler değişmedi. Sonraki koşu 13/13. |
| Kırılgan locator riski | Liste sütunlarının sırası değişebilir. | Sütun yeri sabit numarayla değil, `DPI`, `Sens` ve `eDPI` başlık metinleriyle bulunuyor. Detayda `data-field` öznitelikleri kullanılıyor. |
| Yazım farkı | Liste `800.00`, detay `800` gösterebiliyor. | Değerler metin olarak değil, `BigDecimal` ile sayısal karşılaştırılıyor. |

## K2.6 Çalıştırma sonucu

| Koşu | Ortam | Commit | Sonuç |
| --- | --- | --- | --- |
| Yerel 1 | Windows 11, Firefox 162 headless | `908a12f` | 13/13 geçti |
| [CI 49858456722](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/runs/49858456722) | Ubuntu 24.04, headless Firefox | `3a4e79b` | 13/13 geçti, 0 atlanan |
| Yerel 2 | Windows 11, Firefox 162 headless | `3a4e79b` | 12/13, PS-07A sayfa yükleme zaman aşımı |
| Yerel 3 | Windows 11, Firefox 162 headless | `a1d79ec` | 13/13 geçti |
| [CI 49863573573](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/runs/49863573573) | Ubuntu 24.04, headless Firefox | `a1d79ec` | 13/13 geçti, 0 atlanan |

Test kodu `a1d79ec` sonrasında değişmedi. Sonraki belge commit'leri de aynı testleri CI'da yeniden çalıştırır. [Güncel koşular](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/workflows/ui.yml)

![GitHub Actions: a1d79ec üzerinde 13 vaka, 0 hata, 0 atlanan](img/ci-actions.png)

Repo 16 Aralık 2026’da `bil002-cs2skins-ui-24010903030` adından `bil002-prosettings-ui-24010903030` adına geçirildi. Yukarıdaki görüntü, ad değişikliğinden önceki gerçek koşuya aittir.

![Cucumber HTML raporu, üçüncü yerel koşu: 13/13 geçti](img/cucumber.png)

[Cucumber HTML raporu (Yerel 3)](test-kanitlari/cucumber.html)

**Sınırlılıklar:** Testler canlı ve üçüncü taraf bir siteye bağlıdır. Site tasarımı değişirse, erişimi kısıtlarsa veya örnek oyuncunun sayfası kaldırılırsa ilgili vakalar kalır. Tablo araması test edilmemektedir.
