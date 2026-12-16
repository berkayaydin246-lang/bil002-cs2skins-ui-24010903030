package tr.edu.sakarya.bil002.cs2skins.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Sayfada gösterilen çözünürlük ve en-boy oranı. */
public record DisplaySettings(int width, int height, int ratioWidth, int ratioHeight) {
    /** 1366x768 gibi tam 16:9 olmayan standart ekranlar için. 4:3 ile 5:4 arasındaki fark yaklaşık %6'dır. */
    private static final double TOLERANCE = 0.01;
    private static final Pattern RESOLUTION = Pattern.compile("(\\d+)\\s*[x×]\\s*(\\d+)");
    private static final Pattern RATIO = Pattern.compile("(\\d+):(\\d+)");

    public static DisplaySettings parse(String resolution, String ratio) {
        Matcher size = match(RESOLUTION, resolution);
        Matcher sides = match(RATIO, ratio);
        return new DisplaySettings(Integer.parseInt(size.group(1)), Integer.parseInt(size.group(2)),
                Integer.parseInt(sides.group(1)), Integer.parseInt(sides.group(2)));
    }

    /** genişlik / yükseklik, oran genişliği / oran yüksekliğine en çok %1 farkla eşit olmalıdır. */
    public boolean ratioMatchesResolution() {
        double actual = (double) width / height;
        double shown = (double) ratioWidth / ratioHeight;
        return Math.abs(actual - shown) / shown <= TOLERANCE;
    }

    private static Matcher match(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text.trim());
        if (!matcher.matches()) {
            throw new AssertionError("Beklenen biçimde olmayan görüntü ayarı: '" + text + "'");
        }
        return matcher;
    }
}
