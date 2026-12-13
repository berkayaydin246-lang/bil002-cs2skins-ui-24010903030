# language: tr
Özellik: xspect koleksiyon kataloğunda gezinme ve arama

  @CL-01
  Senaryo: Anubis kartı doğru koleksiyon detayını açar
    Diyelim ki koleksiyon kataloğu açık
    Eğer ki katalogdan "The Anubis Collection" koleksiyonunu açarsam
    O zaman "The Anubis Collection" koleksiyonunun detayını görürüm

  @CL-02
  Senaryo: Koleksiyon adıyla arama sonuçları daraltır
    Diyelim ki koleksiyon kataloğu açık
    Ve katalogda "The Anubis Collection" koleksiyon kartı görünür
    Ve katalogda "The 2021 Dust 2 Collection" koleksiyon kartı görünür
    Eğer ki "Anubis" koleksiyon adını ararsam
    O zaman katalogda "The Anubis Collection" koleksiyon kartı görünür
    Ve katalogda "The 2021 Dust 2 Collection" koleksiyon kartı görünmez

  @CL-03
  Senaryo: Kasa filtresi Souvenir koleksiyonunu dışarıda bırakır
    Diyelim ki koleksiyon kataloğu açık
    Eğer ki From cases filtresini seçersem
    O zaman katalogda "The Anubis Collection" koleksiyon kartı görünür
    Ve katalogda "The 2021 Dust 2 Collection" koleksiyon kartı görünmez

  @CL-04 @negatif
  Senaryo: Eşleşmeyen bir koleksiyon adı sıfır sonuç verir
    Diyelim ki koleksiyon kataloğu açık
    Eğer ki "bil002-olmayan-koleksiyon" koleksiyon adını ararsam
    O zaman sonuç özeti sıfır koleksiyon gösterir
