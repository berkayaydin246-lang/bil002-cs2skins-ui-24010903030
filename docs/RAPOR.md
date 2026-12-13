# BIL 002 Kısım 2 — xspect.gg test raporu

| Bilgi | Değer |
| --- | --- |
| Öğrenci | Kemal Berkay Aydın · 24010903030 |
| Tarih | 13 Aralık 2026 |
| Kısım 1 | [BankAccount API deposu](https://github.com/berkayaydin246-lang/bil002-bankaccount-24010903030) |
| Kısım 2 | [xspect.gg arayüz testi deposu](https://github.com/berkayaydin246-lang/bil002-cs2skins-ui-24010903030) |

## K2.1 Seçilen uygulama

xspect.gg, hesap açmadan gezinilebilen bir CS2 koleksiyon ve skin kataloğu sunduğu için seçildi. Üç görünüm sınandı. Koleksiyon kataloğunda kart seçme, isimle arama ve kasa filtresi. Koleksiyon detayında skin üyeliği ve nadirlik. Skin detayında kimlik, nadirlik ve koleksiyona dönüş.

2 Aralık 2026 tarihli kullanım koşullarının §3’ü herkese açık sayfalarda gezinmeye izin verir ve hizmeti aksatan katalog kazımayı yasaklar. Selenium’a özel açık izin veya sayısal istek sınırı yayımlanmamıştır. Uygulanan kapsam bir Firefox oturumuyla sıralı, düşük hacimli ve hesapsız gezinmedir. Beklentiler kararlı kimlik, koleksiyon ilişkisi ve nadirlik değerlerine dayanır. [Site koşulları](https://xspect.gg/terms) · [Koleksiyon kataloğu](https://xspect.gg/collections)

## K2.2 Senaryo tablosu

| Feature | Senaryo bildirimi | Gerçek vaka | Pozitif / negatif | Kapsam |
| --- | ---: | ---: | ---: | --- |
| Koleksiyon kataloğu | 4 | 4 | 3 / 1 | Anubis kartı, isim araması, From cases ve boş sonuç |
| Koleksiyon ve skin ilişkileri | 3 | 5 | 5 / 0 | Üç Examples satırı ve iki yönlü gezinme |
| **Toplam** | **7** | **9** | **8 / 1** | |

| Vaka | Girdi ve işlem | Beklenen sonuç |
| --- | --- | --- |
| CL-01 | Anubis kartını aç. | The Anubis Collection başlığı ve `/collections/anubis` yolu. |
| CL-02 | Koleksiyon adında Anubis ara. | Anubis listelenir ve 2021 Dust 2 listeden çıkar. |
| CL-03 | From cases filtresini seç. | Anubis kalır ve Souvenir türündeki 2021 Dust 2 listeden çıkar. |
| CL-04 | `bil002-olmayan-koleksiyon` ara. | Özet `0 collections` gösterir ve kart bulunmaz. |
| REL-01A | Anubis, Black Nile. | İlgili skin kartında Mil-Spec. |
| REL-01B | 2021 Dust 2, Gold Arabesque. | İlgili skin kartında Covert. |
| REL-01C | Cobblestone, Dragon Lore. | İlgili skin kartında Covert. |
| REL-02 | Anubis’ten Black Nile kartını aç. | AWP \| Black Nile başlığı, beklenen yol ve Mil-Spec. |
| REL-03 | Black Nile özetindeki Anubis bağlantısını izle. | Doğru href, Anubis başlığı ve koleksiyondaki Black Nile kartı. |

REL-01A/B/C, aynı Scenario Outline’ın Examples satırlarıdır. Her vaka yeni Firefox oturumunda başlar. [Tam tasarım ve önkoşullar](TEST_TASARIMI.md)

## K2.3 Page Object Model yapısı

| Sınıf | Sorumluluk |
| --- | --- |
| CollectionsPage | Dizin, arama, kategori, kart ve sonuç özeti. |
| CollectionDetailPage | Koleksiyon başlığı ve ilgili skin kartları. |
| SkinDetailPage | Skin başlığı, nadirlik ve Summary bölümündeki koleksiyon bağlantısı. |
| Page | Görünürlük, öğe okumaları, tıklama, URL, başlık ve pencere geçişi. |
| DriverFactory ve BrowserHooks | Firefox kurulumu, her vaka için yeni oturum ve koşum sonunda kapatma. |
| SiteAccess | Aynı alan adındaki 403/429 yanıtları veya tarayıcı doğrulaması görülürse canlı koşuyu durdurma. |
| CatalogSteps ve CucumberTestRunner | Gherkin eşleştirmesi, JUnit assertion’ları, sıralı keşif ve HTML/JSON raporu. |

Java 17, Maven, Selenium 4.54.0, Cucumber-JVM 7.33.0 ve JUnit 5.14.3 kullanıldı. `@After` hata görüntüsünü Cucumber’a ve hedef klasöre yazar. `finally` blokları ağ gözlemini ve Firefox’u kapatır.

## K2.4 Bekleme stratejisi

Step Definitions, yalnızca Page Object metotlarını çağırır. Katalogda erişilebilir giriş ve bağlantı adresleri, detayda başlık ve Summary alanındaki anlamsal konumlar kullanılır. WebDriverWait öğenin görünürlüğünü ve tıklanabilirliğini, adresi ve yeni sayfa başlığını bekler. Dinamik öğe okuması aynı açık bekleme içinde yeniden bulma yapabilir. Navigasyon, yeni pencere oluşursa WebDriver bağlamını değiştirir. Gerçek WebDriver tıklamasından önce hedef görünümün ortasına alınır. Sabit uyku ve otomatik senaryo tekrarı kullanılmaz.

## K2.5 Karşılaşılan sorunlar ve REL-03

| Gözlem | Değerlendirme ve düzeltme |
| --- | --- |
| Erken başlık okuması | Önceki Windows tam koşusunda URL değiştiğinde eski başlık görüldü. Başlık değişimi için açık bekleme eklendi. |
| Kasa filtresi seçicisi | Önceki tam koşuda seçici beklemesi durdu. Görünen From cases etiketi ve yenilenen sonuç özeti ile düzeltildi. CL-03 nihai CI’da geçti. |
| CL-01, nihai CI | Reject düğmesinin görünmez olma beklemesi doldu. Son kod isteğe bağlı çerez bildiriminin kapanmasını test önkoşulu yapmıyor ve bağlantıyı görünümün ortasına alıyor. Bu değişiklikten sonra CL-01 canlıya tekrar gönderilmedi. |
| REL-02, nihai CI | Başlık okunurken DOM öğesi değişti. Başlık ve bağlantı okumaları açık bekleme içinde öğeyi yeniden buluyor. Bu değişiklikten sonra REL-02 canlıya tekrar gönderilmedi. |
| REL-03, nihai CI | `StaleElementReferenceException` bağlantının metni okunurken, tıklamadan önce oluştu. Gerçek Firefox görüntüsü xspect’in `500 / Something went wrong` ekranını gösterdi. HTTP yanıt kodu ve sunucu kök nedeni bu kanıttan çıkarılamaz. |
| REL-03, son hedefli Windows kontrolü | Gerçek href `/collections/anubis`, target özelliği yok, merkezde bağlantının kendisi ve tek pencere görüldü. Tıklamadan sonra tek pencere `/weapons/awp/black-nile` yolunda kaldı. Süre aşımı yeniden üretildi. |

**REL-03 açık.** Nihai yerel denemede locator, href, yeni sekme ve merkez noktasında örtüşme hipotezleri verilerle sınandı. JavaScript gezinmesinin kesin nedeni veya bir site kusuru doğrulanamadı. CI’daki hazırlık hatası ile yerelde tıklama sonrası görülen zaman aşımı ayrı gözlemlerdir. Assertion’lar ve senaryo korunuyor. [Ayrıntılı inceleme](REL-03_INCELEME.md)

![REL-03 için CI Firefox ekranı, tıklama öncesinde görünen xspect 500 sayfası](img/rel-03-ci.png)

[REL-03’ün hedefli Windows koşusunun ekranı](img/rel-03-yerel.png)

## K2.6 Çalıştırma sonucu ve kanıt

| Koşu | Gerçek kapsam | Sonuç |
| --- | --- | --- |
| Önceki Windows koşularının vaka birleşimi | Farklı tam ve hedefli koşular, 9 farklı vaka | 8 geçti, REL-03 zaman aşımı. |
| **Tek nihai GitHub Actions tam koşusu** | Ubuntu 24.04, Java 17, Firefox 161.0 headless, geckodriver 0.37.1, 9 vaka | **6 geçti, 3 hata, 0 atlama. BUILD FAILURE.** |
| Son yerel hedefli tanı | Windows, Firefox 162.0 headless, yalnız REL-03 | 1 zaman aşımı. Diğer 8 vaka filtre dışı. |
| Son temiz Maven dry run (`ef79005`) | 2 feature, 7 bildirim, 9 keşfedilen vaka | Adım eşleşmeleri başarılı. Tarayıcı kullanılmadı. |
| Güncel commit için canlı koşu ön kontrolü (`ef79005`) | Standart HTTP istemcisiyle koleksiyon dizinine tek erişim | HTTP 403. Yeni canlı koşu başlatılmadı, 0 canlı vaka çalıştı. |

Son gerçekleşen tam CI’da CL-02, CL-03, CL-04 ve REL-01A/B/C geçti. CL-01, REL-02 ve REL-03 hata verdi. Üç Outline satırının her biri gerçekten çalıştı ve geçti. Bu koşu `e57b04d` üzerinde elle tetiklendi. O koşuda 403, 429 veya CAPTCHA kaydedilmedi. [GitHub Actions koşusu](https://github.com/berkayaydin246-lang/bil002-cs2skins-ui-24010903030/actions/runs/49111941231) · [Cucumber HTML](test-kanitlari/cucumber.html) · [Vaka bazlı koşum özeti](test-kanitlari/sonuc-ozeti.json)

13 Aralık 2026’daki son kalite kontrolünde kullanım koşullarının 2 Aralık tarihli sürümü incelendi. Standart HTTP istemcisinin `/collections` isteği 403 ile reddedilince Selenium ve GitHub Actions tetiklenmedi. Bu cevap ön kontrol istemcisinin erişimini gösterir. Yeni bir Firefox veya CI sonucu yoktur. CL-01 ve REL-02 düzeltmeleri için canlı doğrulama açık kaldı. Erişim reddi, REL-03 için yeni davranış kanıtı sağlamadı. Test kodu, senaryolar, beklentiler ve CI yapılandırması aynı kaldı. [Erişim ve dry run özeti](test-kanitlari/erisim-on-kontrolu.json) · [Site koşulları](https://xspect.gg/terms)

![Tek nihai GitHub Actions koşusunun gerçek Cucumber raporu](img/cucumber-ci.png)

| PDF ölçütü | Karşılık |
| --- | --- |
| s. 26–27, herkese açık hedef, iki sayfa veya işlev ve ayrı repo | xspect’in üç görünümü ve ayrı Kısım 2 deposu. |
| s. 28–29, iki feature ve en az altı senaryo, pozitif ve negatif | 2 feature, 7 bildirim, 9 gerçek vaka, CL-04 negatif. |
| Scenario Outline ve Examples | REL-01A/B/C. Üçü gerçek CI koşusunda geçti. |
| En az iki Page Object ve locator ayrımı | Üç somut Page Object. Step Definitions içinde locator yok. |
| Explicit wait ve anlamlı assertion | WebDriverWait ve JUnit. Tüm vaka beklentileri tabloda. |
| `mvn test`, koşucu ve README | Derleme ve dry run başarılı. Gerçek CI koşusu tamamlandı, üç hata açıkça raporlandı. |
| Rapor, HTML, görsel, headless ve CI | Bu bölüm, Cucumber HTML, Firefox görüntüleri ve elle tetiklenen CI kanıtı. |

[README ve çalıştırma](../README.md)
