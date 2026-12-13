# BIL 002 Kısım 2 — xspect.gg arayüz testleri

Java 17, Maven, Selenium 4, Cucumber-JVM ve JUnit 5 ile xspect’in herkese açık koleksiyon kataloğu, koleksiyon detayı ve skin detayı sınanır. Testler Firefox ile sıralı çalışır. [Test tasarımı ve PDF izlenebilirliği](docs/TEST_TASARIMI.md) · [xspect kullanım koşulları](https://xspect.gg/terms)

## Çalıştırma

Java 17, Maven ve Firefox gerekir. Firefox ve geckodriver standart konumlarda ise Selenium Manager sürücüyü çözümler. Özel kurulumlarda `FIREFOX_BINARY` ve `GECKODRIVER_PATH` ortam değişkenleri çalıştırılabilir dosyaları seçer.

Önce, siteye bağlanmadan adım eşleşmeleri kontrol edilebilir.

```text
mvn -B -ntp test "-Dcucumber.execution.dry-run=true"
```

Canlı testleri başlıksız Firefox ile başlatmak için repo kökünde çalıştırın.

```text
mvn -B -ntp test
```

Görünür Firefox seçeneği `mvn -B -ntp test "-Dui.headless=false"` komutudur. Canlı koşu herkese açık gezinme, arama ve filtrelemeyle sınırlıdır. HTTP 403/429 veya bir tarayıcı doğrulama ekranı görülürse sonraki senaryolar tarayıcı açmadan durur.

| Çıktı | Konum |
| --- | --- |
| Cucumber HTML ve JSON | `target/cucumber.html` ve `target/cucumber.json` |
| JUnit/Surefire sonuçları | `target/surefire-reports/` |
| Başarısız adım görüntüsü | Cucumber eki ve `target/screenshots/` |

Sonuçları arşivlemeden aynı çıktı yollarına yeni bir koşu yazmayın. Dry run yalnızca yapı ve adım eşleşmesi kontrolüdür.

## GitHub Actions

**xspect Firefox E2E** iş akışı elle tetiklenir. Ubuntu 24.04 üzerinde Java 17 ve headless Firefox ile tek iş, sıralı dokuz vaka çalıştırır. Test başarısız olursa iş akışı başarısız olur ve raporların yüklenmesi yine denenir. [İş akışı](.github/workflows/ui.yml)

13 Aralık 2026’daki tek tam CI koşusunda 6 vaka geçti ve 3 vaka hata verdi. Ardından test altyapısı düzeltildi. Son yerel hedefli denemede REL-03 zaman aşımı açık kaldı. [Sonuç ve kanıtlar](docs/RAPOR.md) · [GitHub Actions](https://github.com/berkayaydin246-lang/bil002-cs2skins-ui-24010903030/actions/runs/49111941231)

Son kalite kontrolünde, `ef79005` üzerindeki çevrimdışı derleme ve dokuz vakanın dry run keşfi başarılı oldu. Koleksiyon dizini erişim ön kontrolünde HTTP 403 döndürdüğü için yeni canlı koşu başlatılmadı. CL-01 ve REL-02 düzeltmelerinin canlı doğrulaması açık. [Erişim ve dry run özeti](docs/test-kanitlari/erisim-on-kontrolu.json)

## Proje yapısı

```text
pom.xml
docs/
  ASAMA_0_KURULUM.md
  RAPOR.md
  REL-03_INCELEME.md
  TEST_TASARIMI.md
src/test/
  resources/features/
    koleksiyon_katalogu.feature
    koleksiyon_skin_iliskileri.feature
  java/tr/edu/sakarya/bil002/cs2skins/
    pages/
    support/
    stepdefs/
    runner/
```

[Kurulum ve sınıf sorumlulukları](docs/ASAMA_0_KURULUM.md)
