package tr.edu.sakarya.bil002.cs2skins.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Sayfada gösterilen fare ayarları. Değerler ondalık hata oluşmaması için BigDecimal tutulur. */
public record MouseSettings(BigDecimal dpi, BigDecimal sensitivity, BigDecimal edpi) {

    public static MouseSettings parse(String dpi, String sensitivity, String edpi) {
        return new MouseSettings(new BigDecimal(dpi), new BigDecimal(sensitivity), new BigDecimal(edpi));
    }

    /** eDPI = DPI × hassasiyet. Sonuç, sayfadaki eDPI'nin ondalık basamak sayısına yuvarlanır. */
    public BigDecimal expectedEdpi() {
        return dpi.multiply(sensitivity).setScale(edpi.scale(), RoundingMode.HALF_UP);
    }

    /** 800 ile 800.00 aynı sayıdır. Karşılaştırma yazıma değil sayısal değere bakar. */
    public boolean sameValues(MouseSettings other) {
        return dpi.compareTo(other.dpi) == 0
                && sensitivity.compareTo(other.sensitivity) == 0
                && edpi.compareTo(other.edpi) == 0;
    }
}
