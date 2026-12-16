package tr.edu.sakarya.bil002.cs2skins.smoke;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import tr.edu.sakarya.bil002.cs2skins.support.DriverFactory;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Geçici CI erişim denemesi, arama yok. Tek oturum, dört sayfa. Ana dala alınmaz. */
class ProSettingsSmokeTest {
    @Test
    void listeDetayTakimVeOlmayanOyuncu() throws Exception {
        var access = new SiteAccess();
        var driver = DriverFactory.create();
        try (var network = access.observe(driver)) {
            var wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            wait.ignoring(StaleElementReferenceException.class);
            By names = By.cssSelector("#pro-list-table tbody .name a[href*='/players/']");
            driver.get(SiteAccess.ORIGIN + "lists/cs2/");
            access.check(driver);
            wait.until(d -> !d.findElements(names).isEmpty());
            report(driver, "liste satir=" + driver.findElements(names).size());

            wait.until(d -> d.findElements(names).stream().filter(e -> e.getText().equals("ZywOo")).findFirst().orElse(null)).click();
            wait.until(d -> d.getCurrentUrl().endsWith("/players/zywoo/"));
            access.check(driver);
            assertEquals("ZywOo", wait.until(d -> d.findElement(By.tagName("h1")).getText()));
            String dpi = field(wait, "#cs2_mouse", "dpi");
            String sens = field(wait, "#cs2_mouse", "sensitivity");
            String edpi = field(wait, "#cs2_mouse", "edpi");
            report(driver, "detay " + dpi + " x " + sens + " = " + edpi + ", " + field(wait, "#cs2_video_settings", "resolution")
                    + " " + field(wait, "#cs2_video_settings", "aspect_ratio"));
            assertTrue(new BigDecimal(dpi).multiply(new BigDecimal(sens)).subtract(new BigDecimal(edpi)).abs()
                    .compareTo(new BigDecimal("0.5")) <= 0);

            driver.get(SiteAccess.ORIGIN + "teams/team-vitality/");
            access.check(driver);
            report(driver, "takim h1=" + wait.until(d -> d.findElement(By.tagName("h1")).getText()) + " oyuncu="
                    + driver.executeScript("return [...new Set([...document.querySelectorAll('main a[href*=\"/players/\"], #content a[href*=\"/players/\"], article a[href*=\"/players/\"], section a[href*=\"/players/\"]')].map(a => new URL(a.href).pathname))].slice(0, 8).join(',')"));

            driver.get(SiteAccess.ORIGIN + "players/bil002-olmayan-oyuncu/");
            access.check(driver);
            Object status = driver.executeScript("return performance.getEntriesByType('navigation')[0].responseStatus");
            report(driver, "olmayan http=" + status + " h1=" + wait.until(d -> d.findElement(By.tagName("h1")).getText()));
            assertEquals(404L, status);
            access.ensureAvailable();
            System.out.println("SMOKE TAMAM");
        } finally {
            Files.createDirectories(Path.of("target/screenshots"));
            Files.write(Path.of("target/screenshots/smoke.png"), driver.getScreenshotAs(OutputType.BYTES));
            driver.quit();
        }
    }

    private static String field(WebDriverWait wait, String section, String field) {
        return wait.until(d -> d.findElement(By.cssSelector(section + " tr[data-field='" + field + "'] td")).getText().trim());
    }

    private static void report(FirefoxDriver driver, String text) {
        System.out.println("SMOKE " + text + " || " + driver.executeScript("return performance.getEntriesByType('resource')"
                + ".filter(r => ['xmlhttprequest','fetch'].includes(r.initiatorType) && new URL(r.name).host === 'prosettings.net')"
                + ".map(r => new URL(r.name).pathname + ' ' + r.responseStatus).join(' ')"));
    }
}
