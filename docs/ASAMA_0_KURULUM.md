# Kısım 2 — Kurulum ve mimari

xspect.gg, CS2 koleksiyonları ve skin bilgilerini herkese açık sunduğu ve sayfalarında anlamlı gezinme, arama ve filtreleme akışları bulunduğu için seçildi. Ayrı GitHub deposu ve Java/Maven kurulumu kullanılıyor. [Test tasarımı ve site kapsamı](TEST_TASARIMI.md)

| Bileşen | Sürüm |
| --- | --- |
| Java | Eclipse Temurin 17.0.21.1, Maven derleme hedefi 17 |
| Maven | 3.9.16 |
| Firefox ve geckodriver | 162.0 ve 0.37.1 |
| Selenium | 4.54.0 |
| Cucumber-JVM | 7.33.0 |
| JUnit | Jupiter 5.14.3 ve Platform 1.14.3 |

| Sınıf | Sorumluluk |
| --- | --- |
| `CollectionsPage` | Liste, arama, kasa filtresi, sonuç kartları ve boş durum |
| `CollectionDetailPage` | Koleksiyon başlığı ve ilgili skin kartları |
| `SkinDetailPage` | Skin başlığı, nadirlik özeti ve koleksiyon bağlantısı |
| `Page` | Ortak WebDriverWait, tıklanabilirlik, görünürlük ve gezinme |
| `DriverFactory` | Firefox, normal veya headless seçenek, sürücü ve sayfa yükleme süresi |
| `SiteAccess` | Aynı alan adındaki 403/429 yanıtları ve erişim doğrulama ekranları için koşuyu durdurma |
| `BrowserHooks` | Her vaka için yeni oturum, ağ gözlemcisi, hata görüntüsü ve kaynakları kapatma |
| `CatalogSteps` | Gherkin adımları, Page Object kullanımı ve JUnit assertion’ları |
| `CucumberTestRunner` | JUnit Platform discovery, sıralı çalıştırma ve Cucumber raporları |

Canlı site eylemleri ve beklemeleri erişim durumunu kontrol eder. Firefox BiDi aynı alan adındaki 403/429 yanıtlarını gözler. Bir erişim engeli kaydedildiğinde mevcut oturum kapanır ve kalan vakalar canlı tarayıcı açamaz. Süre aşımı veya assertion hatası ayrı hata kanıtı üretir. [Çalıştırma komutları](../README.md)

İlk canlı koşuda iki gezinme vakası URL değiştikten sonra eski sayfa başlığını gördü. Page Object, detay gezinmesinde adresin yanında başlığın yenilenmesini de bekliyor. Kasa filtresinin ilk seçicisi tıklanabilir öğe bulamadı. Filtre görünür `From cases` metniyle seçiliyor ve sonuç özetinin yenilenmesi bekleniyor.

İlk odaklı koşuda çerez bildirimi için kullanılan metin seçicisi önce görünmeyen bir `Reject` düğmesini döndürdü ve dört vaka eylem adımında zaman aşımına uğradı. Çerez bildirimi varsa Page Object şimdi görünür `Reject` öğesini seçiyor ve aynı öğenin kapanmasını bekliyor. Bağlantı ve filtre seçimleri de görünür, etkin öğelere uygulanıyor.

Nihai CI, bildirimin kapanmasını beklemenin ayrıca zaman aşımına yol açabildiğini gösterdi. Son kod tıklama hedefini görünümün ortasına alıyor. Başlık ve bağlantı okumaları, DOM yenilenirse aynı WebDriverWait süresi içinde görünür öğeyi yeniden buluyor. [Nihai sonuç ve kapsam](RAPOR.md)

REL-03, skin sayfasındaki tüm koleksiyon bağlantıları yerine Summary bölümünün `Collection` alanındaki bağlantıyı kullanıyor. Bağlantı gerçek WebDriver tıklamasından önce görünümün ortasına kaydırılıyor. Bu vaka aynı koleksiyon başlığını ve kart üyeliğini doğrulamaya devam ediyor.

Cucumber 7.33.0 keşif sırasında dizin için paket seçici öneriyor. PDF s. 28 §6’da tarif edilen `@SelectClasspathResource("features")` korunuyor. Dry run her iki feature ve dokuz vakayı keşfetti.
