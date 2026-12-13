# language: tr
Özellik: xspect koleksiyon ve skin ilişkileri

  @REL-01
  Senaryo taslağı: <vaka> Skin kartı koleksiyondaki nadirliği gösterir
    Diyelim ki "<koleksiyon>" koleksiyon detayı açık
    O zaman koleksiyondaki "<skin>" skin kartının nadirliği "<nadirlik>" olur

    Örnekler:
      | vaka    | koleksiyon                 | skin           | nadirlik |
      | REL-01A | The Anubis Collection      | Black Nile     | Mil-Spec |
      | REL-01B | The 2021 Dust 2 Collection | Gold Arabesque | Covert   |
      | REL-01C | The Cobblestone Collection | Dragon Lore    | Covert   |

  @REL-02
  Senaryo: Anubis kartından Black Nile detayına geçilir
    Diyelim ki "The Anubis Collection" koleksiyon detayı açık
    Eğer ki koleksiyondan "Black Nile" skinini açarsam
    O zaman "Black Nile" skin detayında "AWP | Black Nile" başlığı ve "Mil-Spec" nadirliği görünür

  @REL-03
  Senaryo: Black Nile detayındaki köken bağlantısı Anubis koleksiyonuna döner
    Diyelim ki "Black Nile" skin detayı açık
    Eğer ki skin detayındaki "The Anubis Collection" koleksiyon bağlantısını izlersem
    O zaman "The Anubis Collection" koleksiyonunun detayını görürüm
    Ve koleksiyonda "Black Nile" skin kartı görünür
