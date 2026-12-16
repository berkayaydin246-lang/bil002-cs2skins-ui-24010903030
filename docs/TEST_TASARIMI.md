# Test tasarımı ve izlenebilirlik

Adım metotları `PlayerSteps` sınıfındadır ve locator içermez. Bütün beklemeler `Page.until` üzerinden 20 saniyelik `WebDriverWait` ile yapılır. Her vaka yeni bir Firefox oturumunda başlar.

## Vakalar

| Vaka | Tür | Test girdisi | Adım metotları | Page Object | Beklenen sonuç |
| --- | --- | --- | --- | --- | --- |
| PS-01 | Pozitif | — | `openList`, `expectPlayerRows` | `Cs2PlayersPage.open`, `players`, `rowCount` | En az bir satır var. Her satırda boş olmayan bir ad ve benzersiz bir detay adresi var. |
| PS-02 | Pozitif | Listenin 1. satırı | `openList`, `followTeam`, `expectSelectedTeam`, `expectPlayerInRoster` | `Cs2PlayersPage.row`, `follow`, `TeamPage.cs2RosterLinks` | Takım sayfasının başlığı listedeki takım adı. CS2 kadrosunda seçilen oyuncunun bağlantısı var. |
| PS-03 | **Negatif** | `bil002-olmayan-oyuncu` | `openMissingPlayer`, `expectNotFound`, `expectNoSettings` | `PlayerDetailPage.open`, `responseStatus`, `hasSettings` | HTTP 404, başlık `404`, hiç ayar satırı yok. |
| PS-04 | Pozitif | Listenin 1. satırı | `openList`, `followPlayer`, `expectSelectedPlayer` | `Cs2PlayersPage.row`, `follow`, `PlayerDetailPage` | Detay başlığı ve adresi listede seçilen oyuncuya ait, ayarlar görünür. |
| PS-05A/B/C | Pozitif, Outline | ZywOo, b1t, kscerato | `openPlayer`, `expectEdpiFormula` | `PlayerDetailPage.mouseSettings` | eDPI = DPI × hassasiyet |
| PS-06A/B/C/D | Pozitif, Outline | NiKo, ropz, w0nderful, Jimpphat | `openPlayer`, `expectAspectRatio` | `PlayerDetailPage.displaySettings` | genişlik ÷ yükseklik, gösterilen orana en çok %1 farkla eşit |
| PS-07A/B | Pozitif, Outline | Listenin 1. ve 20. satırı | `openList`, `followPlayer`, `expectSameSettings` | `Cs2PlayersPage.row`, `PlayerDetailPage.mouseSettings` | Detaydaki DPI, hassasiyet ve eDPI listede okunanlarla sayısal olarak aynı |

PS-05 ve PS-06'daki oyuncu adları yalnız **hangi sayfanın açılacağını** belirler. Beklenen DPI, eDPI veya çözünürlük değeri testlerde yazılı değildir. PS-02, PS-04 ve PS-07 oyuncu adı da içermez, koşu anında listede kim varsa onu kullanır.

## Hesaplamalar

| Kural | Kod | Formül |
| --- | --- | --- |
| eDPI | `MouseSettings.expectedEdpi` | `DPI × hassasiyet`, sayfadaki eDPI'nin ondalık basamak sayısına `HALF_UP` yuvarlanır |
| En-boy oranı | `DisplaySettings.ratioMatchesResolution` | `abs(g/y − a/b) / (a/b) ≤ 0,01` |
| Liste ve detay | `MouseSettings.sameValues` | Üç değer için `BigDecimal.compareTo == 0`. `800` ile `800.00` eşit sayılır. |

- **Neden `BigDecimal`?** `double` ile 800 × 1.337 gibi çarpımlarda ikili gösterim hatası oluşabilir.
- **Neden %1?** 1366×768 gibi ekranlar 16:9 olarak adlandırılır ama oranı tam 16:9 değildir. 4:3 ile 5:4 arasındaki fark yaklaşık %6 olduğu için yanlış oran yine yakalanır.

Hesaplama sınıfları yanlış değerlerle de denendi: 800 × 1.337 için 1069.7, 1280×960 için 5:4 ve 1920×1080 için 16:10 reddedildi.

## Locator'lar

| Sayfa | Öğe | Locator |
| --- | --- | --- |
| `Page` | Sayfa başlığı | `h1` |
| `Cs2PlayersPage` | Satırlar | `#pro-list-table tbody tr` |
| | Sütun başlıkları | `#pro-list-table thead th`. Sütun sırası başlık metninden bulunur. |
| | Oyuncu bağlantısı | `.name a[href*='/players/']` (satır içinde) |
| | Takım bağlantısı | `a[href*='/teams/']` (satır içinde) |
| `PlayerDetailPage` | Fare ayarı | `#cs2_mouse tr[data-field='dpi'] td`, `sensitivity`, `edpi` |
| | Görüntü ayarı | `#cs2_video_settings tr[data-field='resolution'] td`, `aspect_ratio` |
| `TeamPage` | CS2 kadrosu | `CS2 Player Roster` başlığını içeren bölümdeki `h4/a[contains(@href,'/players/')]` |

## Beklemeler

| Durum | Beklenen koşul |
| --- | --- |
| Liste açılışı | Tabloda en az bir satır |
| Tıklama | `elementToBeClickable`, sonra hedefin ekran ortasına alınması ve gerçek tıklama |
| Sayfa geçişi | `urlToBe(hedef adres)`, sonra görünür `h1` |
| Metin okuma | Öğenin görünür olması. DOM yenilenirse öğe aynı süre içinde yeniden bulunur. |

`Thread.sleep` ve otomatik test tekrarı yoktur.

## Kapsam dışı bırakılan: tablo araması

Arama kutusu ilk tasarımda vardı ve yerelde çalıştı. GitHub Actions'ta ise aramanın çağırdığı `/wp-json/pro/v1/pro-list/` isteği HTTP 403 aldı ([koşu](https://github.com/berkayaydin246-lang/bil002-prosettings-ui-24010903030/actions/runs/49850121309)). Site ayrıca robots.txt'de `/wp-json/` yolunu botlara kapatıyor. Engeli aşmaya çalışmak yerine arama kapsamdan çıkarıldı. Kalan akışlar siteye arka planda böyle bir istek göndermiyor. Aramanın çalışıp çalışmadığı bu projede test edilmiyor.
