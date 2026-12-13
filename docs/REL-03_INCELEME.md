# REL-03 — köken bağlantısı incelemesi

| Olasılık | Önceki kanıt ve kontrol |
| --- | --- |
| Yanlış öğe | Son Windows görüntüsünde Summary altındaki The Anubis Collection bağlantısı görünüyordu. REL-03, `Collection` tanım satırındaki bağlantıyı seçiyor ve metnini doğruluyor. |
| Yanlış hedef adres | Önceki XPath `/collections/anubis` değerini zaten arıyordu. Nihai kod, semantik olarak seçilen bağlantının gerçek çözülmüş href değerini tıklamadan önce bağımsız assertion ile doğruluyor. |
| Yeni sekme veya yanlış pencere | Önceki kod yalnız mevcut pencerenin URL’sini okuyor ve pencere sayısını kaydetmiyordu. Yeni kod tıklamadan önce pencere kümesini alıyor, tek bir yeni pencere oluşursa ona geçiyor ve beklenen Anubis adresini doğrulamayı sürdürüyor. |
| JavaScript gezinmesi veya zamanlama | İlk tam koşuda URL beklemesi geçmesine rağmen önceki başlık okunmuştu. Başlığın yenilenmesi için açık bekleme eklendi. Son Windows tekrarında mevcut pencere URL’si 12 saniye boyunca Black Nile olarak kaldı. |
| Çerez bildirimi veya örtüşme | İlk hedefli tekrardaki gizli Reject düğmesi test altyapısı hatasıydı. Görünür düğme seçimi düzeltildi. Son Windows ekranında çerez bildirimi yoktu ve bağlantı ekranın ortasındaydı. Yeni kod tıklama öncesi bağlantı merkezindeki öğeyi ve pencere sayısını günlükler. |
| Gerçek site kusuru | Önceki kanıt, tıklamanın beklenen sayfaya ulaşmadığını gösteriyor. Site kusuru ve istemci tarafındaki kesin mekanizma kanıtlanmadı. |

Önceki Windows koşuları yeni uygulama kodundan önce yapılmıştır. Ayrı bir canlı teşhis ziyareti yerine yeni gözlemler tek nihai CI koşusunun mevcut REL-03 vakasında toplanır. Beklenen Anubis başlığı ve Black Nile üyelik assertion’ları korunur.

## Nihai gözlemler

- GitHub Actions’da bağlantı metni okunurken DOM öğesi geçersizleşti. Tıklamadan önce oluşan hata görüntüsü xspect’in `500 / Something went wrong` ekranını gösterdi. Transport durumu veya backend kök nedeni ölçülmedi. [CI raporu](test-kanitlari/cucumber.html) · [Firefox görüntüsü](img/rel-03-ci.png)
- DOM okumaları bekleme içinde yeniden konumlandırıldı. Tek hedefli Windows tanısında `href=/collections/anubis, target=null, center=link, windows=1` kaydedildi. Selenium tıklamasından sonra `path=/weapons/awp/black-nile, windows=1` kaydedildi. URL beklemesi yeniden zaman aşımına uğradı. [Tanı özeti](test-kanitlari/sonuc-ozeti.json) · [Firefox görüntüsü](img/rel-03-yerel.png)

Yerel tanı görünür doğru öğeyi, doğru href’i, tek pencereyi ve tıklama merkezini doğruladı. O anki fiziksel örtüşme açıklaması desteklenmedi. İstemci gezinmesinin neden tamamlanmadığı ve bunun site kusuru sayılıp sayılmayacağı açık kaldı. REL-03 başarısızlık olarak raporlanır. [Nihai Kısım 2 raporu](RAPOR.md)

Son kalite kontrolü koleksiyon dizini ön kontrolünde HTTP 403 ile durdu. REL-03 bu kontrolde çalışmadı. Gezinmenin önceki zaman aşımı sonucu ve doğrulanmamış kök neden kaydı korunuyor. [Erişim ön kontrolü](test-kanitlari/erisim-on-kontrolu.json)
