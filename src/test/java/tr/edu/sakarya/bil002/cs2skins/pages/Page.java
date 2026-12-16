package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.net.URI;
import java.time.Duration;
import java.util.function.Function;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlToBe;

/** Bütün sayfaların ortak açık bekleme, gezinme ve okuma davranışları. */
abstract class Page {
    private static final By HEADING = By.tagName("h1");

    final WebDriver driver;
    private final SiteAccess access;
    private final WebDriverWait wait;

    Page(WebDriver driver, SiteAccess access) {
        this.driver = driver;
        this.access = access;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.wait.ignoring(StaleElementReferenceException.class);
        this.wait.ignoring(ElementClickInterceptedException.class);
    }

    protected final void navigate(String path) {
        access.ensureAvailable();
        driver.get(SiteAccess.ORIGIN.resolve(path).toString());
        access.check(driver);
    }

    /** Bağlantıya gerçek kullanıcı tıklaması yapar ve hedef adresin açılmasını bekler. */
    protected final void follow(By link, String destination) {
        until(browser -> {
            WebElement element = elementToBeClickable(link).apply(browser);
            if (element == null) {
                return false;
            }
            ((JavascriptExecutor) browser).executeScript(
                    "arguments[0].scrollIntoView({ block: 'center', behavior: 'instant' });", element);
            element.click();
            return true;
        });
        until(urlToBe(destination));
        heading();
    }

    public final String heading() {
        return readVisible(HEADING, WebElement::getText);
    }

    public final String path() {
        access.check(driver);
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    protected final <T> T readVisible(By locator, Function<WebElement, T> read) {
        return until(browser -> browser.findElements(locator).stream()
                .filter(WebElement::isDisplayed).findFirst().map(read).orElse(null));
    }

    protected final <T> T until(ExpectedCondition<T> condition) {
        return wait.until(browser -> {
            access.check(browser);
            return condition.apply(browser);
        });
    }
}
