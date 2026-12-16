# language: tr
Özellik: Oyuncu ayarlarının matematiksel ve sayfalar arası tutarlılığı

  @PS-05
  Senaryo taslağı: <vaka> eDPI, DPI ile hassasiyetin çarpımıdır
    Diyelim ki "<oyuncu>" oyuncusunun detay sayfası açık
    O zaman gösterilen eDPI sayfadaki DPI ile hassasiyetin çarpımına eşittir

    Örnekler:
      | vaka   | oyuncu   |
      | PS-05A | ZywOo    |
      | PS-05B | b1t      |
      | PS-05C | kscerato |

  @PS-06
  Senaryo taslağı: <vaka> En-boy oranı çözünürlükle uyumludur
    Diyelim ki "<oyuncu>" oyuncusunun detay sayfası açık
    O zaman gösterilen en-boy oranı sayfadaki çözünürlüğün genişlik yükseklik oranıyla uyumludur

    Örnekler:
      | vaka   | oyuncu    |
      | PS-06A | NiKo      |
      | PS-06B | ropz      |
      | PS-06C | w0nderful |
      | PS-06D | Jimpphat  |

  @PS-07
  Senaryo taslağı: <vaka> Listedeki fare ayarları detay sayfasıyla aynıdır
    Diyelim ki CS2 oyuncu listesi açık
    Eğer ki listenin <sıra>. sırasındaki oyuncunun detayına geçersem
    O zaman detaydaki DPI, hassasiyet ve eDPI listede okuduğum değerlerle aynıdır

    Örnekler:
      | vaka   | sıra |
      | PS-07A | 1    |
      | PS-07B | 20   |
