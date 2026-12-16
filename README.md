# BIL 002 Kısım 2 — ProSettings.net CS2 arayüz testleri

[prosettings.net](https://prosettings.net/lists/cs2/) üzerindeki CS2 profesyonel oyuncu listesi, oyuncu detayı ve takım sayfaları gerçek Firefox ile test edilir. Java 17, Maven, Selenium 4, Cucumber-JVM ve JUnit 5 kullanılır.

[Rapor](docs/RAPOR.md) · [Test tasarımı ve izlenebilirlik](docs/TEST_TASARIMI.md) · [CI koşuları](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/workflows/ui.yml)

## Neden bu site?

- Giriş, ödeme veya CAPTCHA gerektirmeden gezilen gerçek bir CS2 sitesi.
- Aynı veri iki ayrı sayfada gösteriliyor. Liste ile detay birbirine karşı doğrulanabiliyor.
- Değerler matematiksel olarak bağlı: eDPI = DPI × hassasiyet, en-boy oranı = genişlik ÷ yükseklik. Beklenen sonuç, ezberlenmiş sayı yerine sayfadaki güncel değerlerden hesaplanıyor.
- Seçilen akışlar GitHub Actions üzerinde de çalışıyor.

Sitenin herkese açık bir kullanım şartları sayfası bulunamadı. Otomasyona açık bir izin de açık bir yasak da görülmedi. Bu yüzden testler salt okunur, sıralı ve düşük hacimli gezinmeyle sınırlıdır.

## Test edilen akışlar

| Feature | Vakalar | Konu |
| --- | --- | --- |
| [oyuncu_katalogu.feature](src/test/resources/features/oyuncu_katalogu.feature) | PS-01–PS-04 | Liste, takım kadrosu, olmayan oyuncu (negatif), oyuncu detayına geçiş |
| [oyuncu_ayarlari.feature](src/test/resources/features/oyuncu_ayarlari.feature) | PS-05–PS-07 | eDPI formülü, çözünürlük ve en-boy oranı, liste ile detay tutarlılığı |

7 senaryo bildirimi, 3 Scenario Outline ve toplam 13 çalıştırma.

## Çalıştırma

Java 17, Maven ve Firefox gerekir. Selenium Manager sürücüyü kendisi bulur.

```bash
mvn test
```

| Seçenek | Komut |
| --- | --- |
| Tarayıcıyı görünür açmak | `mvn test "-Dui.headless=false"` |
| Siteye gitmeden adım eşleşmesini görmek | `mvn test "-Dcucumber.execution.dry-run=true"` |
| Firefox veya geckodriver standart konumda değilse | `FIREFOX_BINARY` ve `GECKODRIVER_PATH` ortam değişkenleri |

| Çıktı | Konum |
| --- | --- |
| Cucumber raporu | `target/cucumber.html`, `target/cucumber.json` |
| JUnit sonuçları | `target/surefire-reports/` |
| Başarısız senaryonun ekran görüntüsü | `target/screenshots/` ve Cucumber raporu |

Dry run yalnız adımların eşleştiğini gösterir, test başarısı sayılmaz. Site HTTP 403/429 veya tarayıcı doğrulaması gösterirse ilk vaka **hata** verir, kalanlar siteye gitmeden atlanır. Koşu yeşil görünmez.

## CI

[İş akışı](.github/workflows/ui.yml) her `main` push'unda 13 vakayı headless Firefox ile bir kez çalıştırır. Eksik veya atlanan vaka işi kırmızı yapar. Cucumber, Surefire ve günlük dosyaları artefakt olarak saklanır.

## Proje yapısı

```text
src/test/java/tr/edu/sakarya/bil002/cs2skins/
  pages/      Page, Cs2PlayersPage, PlayerDetailPage, TeamPage
  stepdefs/   PlayerSteps, BrowserHooks
  support/    MouseSettings, DisplaySettings, DriverFactory, SiteAccess
  runner/     CucumberTestRunner
src/test/resources/features/
```

## Önceki çalışma

İlk sürüm xspect.gg için yazılmıştı ve hiçbir tam koşusu yeşil bitmedi. Değişikliğin nedeni [raporda](docs/RAPOR.md#k25-karşılaşılan-sorunlar-ve-çözümler), eski kod ve kanıtlar [a04a764 commit'inde](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/tree/a04a7641c217cd534da80bd86fc8d504b6c8c320).
