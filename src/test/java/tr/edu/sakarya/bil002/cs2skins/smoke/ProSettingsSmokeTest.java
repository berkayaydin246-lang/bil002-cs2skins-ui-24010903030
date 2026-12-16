package tr.edu.sakarya.bil002.cs2skins.smoke;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import tr.edu.sakarya.bil002.cs2skins.support.DriverFactory;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Geçici CI erişim denemesi. Tek oturum, iki sayfa. Ana dala alınmaz. */
class ProSettingsSmokeTest {
    @Test
    void listeAramaVeDetay() throws Exception {
        var access = new SiteAccess();
        var driver = DriverFactory.create();
        try (var network = access.observe(driver)) {
            var wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            wait.ignoring(StaleElementReferenceException.class);
            driver.get(SiteAccess.ORIGIN + "lists/cs2/");
            access.check(driver);
            By names = By.cssSelector("#pro-list-table tbody .name a[href*='/players/']");
            int before = wait.until(d -> {
                int n = d.findElements(names).size();
                return n > 0 ? n : null;
            });
            System.out.println("SMOKE liste satiri=" + before);

            WebElement search = wait.until(d -> d.findElements(By.cssSelector("input[placeholder='Search table']"))
                    .stream().filter(WebElement::isDisplayed).findFirst().orElse(null));
            search.sendKeys("ZywOo");
            wait.until(d -> {
                access.check(d);
                int n = d.findElements(names).size();
                return n > 0 && n != before;
            });
            System.out.println("SMOKE arama satiri=" + driver.findElements(names).size());
            System.out.println("SMOKE istekler=" + driver.executeScript("return performance.getEntriesByType('resource')"
                    + ".filter(r => ['xmlhttprequest','fetch'].includes(r.initiatorType) && r.name.includes('prosettings.net'))"
                    + ".map(r => r.name.split('?')[0] + ' ' + r.responseStatus).join(' | ')"));
            WebElement player = wait.until(d -> d.findElements(names).stream()
                    .filter(e -> e.isDisplayed() && e.getText().equals("ZywOo")).findFirst().orElse(null));
            player.click();
            wait.until(d -> d.getCurrentUrl().endsWith("/players/zywoo/"));
            access.check(driver);
            assertEquals("ZywOo", wait.until(d -> d.findElement(By.tagName("h1")).getText()));

            BigDecimal dpi = value(wait, "dpi");
            BigDecimal sensitivity = value(wait, "sensitivity");
            BigDecimal edpi = value(wait, "edpi");
            System.out.println("SMOKE " + dpi + " x " + sensitivity + " = " + edpi);
            assertTrue(dpi.multiply(sensitivity).subtract(edpi).abs().compareTo(new BigDecimal("0.5")) <= 0);
            access.ensureAvailable();
        } finally {
            Files.createDirectories(Path.of("target/screenshots"));
            Files.write(Path.of("target/screenshots/smoke.png"), driver.getScreenshotAs(OutputType.BYTES));
            driver.quit();
        }
    }

    private static BigDecimal value(WebDriverWait wait, String field) {
        String text = wait.until(d -> d.findElement(By.cssSelector("#cs2_mouse tr[data-field='" + field + "'] td"))
                .getText().trim());
        return new BigDecimal(text);
    }
}
