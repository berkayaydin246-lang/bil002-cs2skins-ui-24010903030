# language: tr
Özellik: CS2 profesyonel oyuncu kataloğu

  @PS-01
  Senaryo: Oyuncu listesi geçerli oyuncu satırlarıyla açılır
    Diyelim ki CS2 oyuncu listesi açık
    O zaman listede her satırın bir oyuncu adı ve kendine ait detay bağlantısı bulunur

  @PS-02
  Senaryo: Takım bağlantısı oyuncuyu kadrosunda gösteren takım sayfasını açar
    Diyelim ki CS2 oyuncu listesi açık
    Eğer ki listenin 1. sırasındaki oyuncunun takım bağlantısını izlersem
    O zaman açılan sayfa listede yazan takıma aittir
    Ve takımın CS2 kadrosunda seçtiğim oyuncu yer alır

  @PS-03 @negatif
  Senaryo: Kayıtlı olmayan bir oyuncu için ayar gösterilmez
    Eğer ki "bil002-olmayan-oyuncu" adresindeki oyuncu sayfasını açmayı denersem
    O zaman sayfanın bulunamadığı bildirilir
    Ve hiçbir oyuncu ayarı gösterilmez

  @PS-04
  Senaryo: Listedeki oyuncu bağlantısı doğru oyuncunun detayını açar
    Diyelim ki CS2 oyuncu listesi açık
    Eğer ki listenin 1. sırasındaki oyuncunun detayına geçersem
    O zaman açılan detay sayfası seçtiğim oyuncuya aittir
