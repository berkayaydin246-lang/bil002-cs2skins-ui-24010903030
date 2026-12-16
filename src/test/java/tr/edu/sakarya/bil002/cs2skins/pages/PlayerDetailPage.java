package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import tr.edu.sakarya.bil002.cs2skins.support.DisplaySettings;
import tr.edu.sakarya.bil002.cs2skins.support.MouseSettings;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.util.Locale;

/** Oyuncu detayı: ad, CS2 fare ayarları, CS2 görüntü ayarları ve bulunamayan oyuncu durumu. */
public final class PlayerDetailPage extends Page {
    private static final String MOUSE = "#cs2_mouse";
    private static final String VIDEO = "#cs2_video_settings";
    private static final By ANY_SETTING = By.cssSelector(MOUSE + " tr[data-field], " + VIDEO + " tr[data-field]");

    public PlayerDetailPage(WebDriver driver, SiteAccess access) {
        super(driver, access);
    }

    /** Sitenin oyuncu adresleri, oyuncu adının küçük harfli halidir. */
    public void open(String player) {
        navigate("/players/" + player.toLowerCase(Locale.ROOT) + "/");
        heading();
    }

    public MouseSettings mouseSettings() {
        return MouseSettings.parse(setting(MOUSE, "dpi"), setting(MOUSE, "sensitivity"), setting(MOUSE, "edpi"));
    }

    public DisplaySettings displaySettings() {
        return DisplaySettings.parse(setting(VIDEO, "resolution"), setting(VIDEO, "aspect_ratio"));
    }

    public boolean hasSettings() {
        return !driver.findElements(ANY_SETTING).isEmpty();
    }

    public int responseStatus() {
        return ((Number) ((JavascriptExecutor) driver).executeScript(
                "return performance.getEntriesByType('navigation')[0].responseStatus")).intValue();
    }

    private String setting(String section, String field) {
        return readVisible(By.cssSelector(section + " tr[data-field='" + field + "'] td"), WebElement::getText).trim();
    }
}
