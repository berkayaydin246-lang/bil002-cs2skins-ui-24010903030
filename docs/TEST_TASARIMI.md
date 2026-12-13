# xspect.gg test tasarımı ve PDF izlenebilirliği

## Seçim ve kapsam

Ödev PDF’si s. 26–29, herkese açık ve otomasyona uygun bir sitede en az iki sayfa veya işlev, iki feature, altı senaryo, pozitif ve negatif akışlar ile Scenario Outline ister. xspect’in ayrık koleksiyon dizini, koleksiyon detayı ve skin detayı öğrenci projesinde hesap açmadan doğrulanabilir. Beklentiler koleksiyon adı, skin adı, nadirlik ve gezinme ilişkilerine dayanır. [Koleksiyon dizini](https://xspect.gg/collections) · [Anubis detayı](https://xspect.gg/collections/anubis) · [Black Nile detayı](https://xspect.gg/weapons/awp/black-nile)

13 Aralık 2026’da incelenen koşulların §3’ü gezinmeye izin veriyor, hizmeti aksatan hızda katalog kazımayı ve kataloğun tamamının kopyalanmasını yasaklıyor. Metinde Selenium’a özel izin veya sayısal istek sınırı bulunmuyor. Seçilen kapsam bir tarayıcıda sıralı, salt okunur gezinme ve filtrelemedir. Hesap, Steam, ödeme, pazaryeri bağlantıları, 3D etkileşimler ve toplu veri toplama kapsam dışındadır. HTTP 403/429 veya CAPTCHA görülürse kalan canlı akış durur. [Kullanım koşulları](https://xspect.gg/terms)

## Vakalar

Her vaka yeni Firefox oturumu ile başlar. Aşağıdaki beklentiler test kodundan önce tanımlandı. Sonuçlar gerçek koşum kanıtında tutulur.

| Kimlik | Tür ve amaç | Önkoşul | Girdi ve adımlar | Beklenen sonuç |
| --- | --- | --- | --- | --- |
| CL-01 | Pozitif. Katalog kartından doğru koleksiyona gitme | Koleksiyon dizini açık | Anubis kartını seç. | Koleksiyon yolu `/collections/anubis`, başlığı The Anubis Collection. |
| CL-02 | Pozitif. Koleksiyon aramasının sonuçları daraltması | Koleksiyon dizini açık, Anubis ve 2021 Dust 2 kartları görünür | Arama alanına `Anubis` gir. | Anubis kartı görünür ve The 2021 Dust 2 Collection sonuç kartları arasında bulunmaz. |
| CL-03 | Pozitif ve dışlama. Kasa kategorisinin üyeliğini sınama | Koleksiyon dizini açık | From cases bağlantısını seç. | Kasa sonuçları açılır, The Anubis Collection görünür ve Souvenir koleksiyonu The 2021 Dust 2 Collection sonuçlarda yer almaz. |
| CL-04 | Negatif. Eşleşmeyen aramayı sınama | Koleksiyon dizini açık | Arama alanına `bil002-olmayan-koleksiyon` gir. | Sonuç özetinde `0 collections` görünür ve koleksiyon sonuç kartı yoktur. |
| REL-01A | Pozitif. Outline örneği 1 | The Anubis Collection detayı erişilebilir | Koleksiyon detayını aç. AWP Black Nile kartının nadirlik etiketini oku. | Kartın skin adı Black Nile, nadirliği Mil-Spec. |
| REL-01B | Pozitif. Outline örneği 2 | The 2021 Dust 2 Collection detayı erişilebilir | Koleksiyon detayını aç. AK-47 Gold Arabesque kartının nadirlik etiketini oku. | Kartın skin adı Gold Arabesque, nadirliği Covert. |
| REL-01C | Pozitif. Outline örneği 3 | The Cobblestone Collection detayı erişilebilir | Koleksiyon detayını aç. AWP Dragon Lore kartının nadirlik etiketini oku. | Kartın skin adı Dragon Lore, nadirliği Covert. |
| REL-02 | Pozitif. Karttan doğru skin detayına gitme | Anubis detayı açık | Black Nile kartını seç. | Skin yolunun sonu `/weapons/awp/black-nile`. Başlık AWP \| Black Nile, özet nadirliği Mil-Spec. |
| REL-03 | Pozitif. Skin özetindeki köken bağlantısını sınama | Black Nile detayı açık | Özetteki The Anubis Collection bağlantısını izle. | Anubis başlığı açılır ve aynı koleksiyonun skin kartları arasında Black Nile görünür. |

From cases filtresi için örnekler yayımlanmış katalogda karşılaştırıldı. Outline satırları ve köken bağlantısı ilgili detay sayfalarındaki verilere dayanır. [Kasa filtresi](https://xspect.gg/collections?tab=cases) · [2021 Dust 2](https://xspect.gg/collections/2021-dust-2) · [Cobblestone](https://xspect.gg/collections/cobblestone)

## PDF kontrol tablosu

| Ölçüt | İzlenebilir kanıt |
| --- | --- |
| Site seçimi, en az iki sayfa veya işlev | Koleksiyon dizini, koleksiyon detayı ve skin detayı. Hesapsız navigasyon, arama ve filtreleme. |
| İki feature, en az altı senaryo, pozitif ve negatif | Koleksiyon kataloğu 4 bildirim ve 4 vaka. Koleksiyon ve skin ilişkileri 3 bildirim ve 5 vaka. Toplam 7 bildirim ve 9 vaka. CL-04 negatif vaka. |
| Scenario Outline ve Examples | REL-01A, REL-01B ve REL-01C üç farklı koleksiyon, skin ve nadirlik ilişkisini sınar. |
| POM ve adımlarda çıplak locator olmaması | CollectionsPage, CollectionDetailPage ve SkinDetailPage. Adımlar Page Object metotlarını çağırır. |
| Açık beklemeler | WebDriverWait ile görünürlük, tıklanabilirlik ve değişen arama veya filtre adresi beklenir. |
| Anlamlı assertion | Yukarıdaki her vaka kart, metin, nadirlik, görünürlük veya koleksiyon ilişkisini doğrular. |
| Java 17, Maven, Selenium 4, Cucumber-JVM, JUnit 5 | Mevcut ayrı repo ve bağımlılıklar. Surefire üzerinden gerçek tarayıcı ve Cucumber raporu. |
| README ve çalıştırma kanıtı | Kurulum komutları, normal ve headless seçenek ve yerel koşum çıktıları. Nihai rapor ve CI sonraki aşamada. |

## Koşum kanıtları

13 Aralık 2026’da Java 17 ile `mvn -B -ntp -o clean test -Dcucumber.execution.dry-run=true` başarılı oldu. Cucumber iki feature, dokuz vaka ve eşleşen adımları doğruladı. Tarayıcı kullanılmadı. Kanıt `target/dry-run/` altında saklandı.

İlk Firefox 162.0 headless koşusunda `mvn -B -ntp test` dokuz vakanın tamamını çalıştırdı. CL-02, CL-04, REL-01A/B/C ve REL-02 geçti. CL-01 ve REL-03 eski başlık nedeniyle assertion hatası verdi. CL-03 seçici beklemesinde zaman aşımına uğradı. İlk koşunun HTML, JSON, Maven günlüğü, Surefire XML’i ve üç Firefox görüntüsü `target/first-live/` altında saklandı.

CL-01, CL-03, REL-02 ve REL-03 için ilk hedefli tekrar çerez bildiriminin gizli düğmesini seçti. Dört vaka eylem adımında zaman aşımına uğradı. Beş vaka etiket filtresinin dışında kaldı. Bu tekrarın kanıtı `target/first-recheck/` altında saklandı.

İkinci hedefli tekrarda CL-01, CL-03 ve REL-02 geçti. REL-03’te tarayıcı Black Nile adresinde kaldığı için gezinme beklemesi zaman aşımına uğradı. Bu tekrarın rapor ve ekran görüntüsü `target/second-recheck/` altında saklandı.

Son koşu yalnız REL-03’ü çalıştırdı. Summary bölümündeki Anubis bağlantısı bulundu ve görünümün ortasına alındı. WebDriver tıklaması döndü fakat tarayıcı 12 saniyelik açık beklemede `/weapons/awp/black-nile` adresinde kaldı. Beklenen Anubis detayı ve üyelik assertion’ına ulaşılamadı. Bu sonuç gezinme zaman aşımı olarak açık tutuldu. Kesin kök neden veya site hatası doğrulanmadı. Yerel HTML ve görüntü, teslim kanıtlarının yerel koşu klasöründe saklandı.

| Vaka | Son doğrulama | Sonuç |
| --- | --- | --- |
| CL-01, CL-03, REL-02 | İkinci hedefli Firefox koşusu | Geçti |
| CL-02, CL-04, REL-01A/B/C | İlk tam Firefox koşusu | Geçti |
| REL-03 | Son tek vakalı Firefox koşusu | Gezinme zaman aşımı |

Dokuz farklı vakanın sekizi en son çalıştırıldığı koşuda geçti. Son tek vakalı koşuda diğer sekiz vaka etiket filtresinin dışında kaldı. 403, 429 veya CAPTCHA kaydedilmedi. Canlı siteye yapılan ziyaretleri sınırlamak için yeni bir tam koşu başlatılmadı.

Bu tablo önceki Windows koşularının vaka birleşimini gösterir. Aşama 6’daki tek yeni tam koşu GitHub Actions’da 6 geçen ve 3 hata ile tamamlandı. Nihai CI ve daha sonraki tek yerel tanı, ayrı sonuçlar halinde raporda bulunur. [Nihai sonuçlar ve kanıt](RAPOR.md)

Güncel `ef79005` için son temiz Maven dry run dokuz vakayı ve adım eşleşmelerini doğruladı. Koleksiyon dizininin erişim ön kontrolü HTTP 403 döndürdüğü için canlı aşamaya geçilmedi. Yukarıdaki geçmiş sonuçlar ayrı tutuldu. [Son kalite kontrolü](test-kanitlari/erisim-on-kontrolu.json)
