package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.net.URI;
import java.time.Duration;
import java.util.Set;
import java.util.function.Function;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

abstract class Page {
    private static final By HEADING = By.cssSelector("main h1");

    final WebDriver driver;
    private final SiteAccess access;
    private final WebDriverWait wait;

    Page(WebDriver driver, SiteAccess access) {
        this.driver = driver;
        this.access = access;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected final void navigate(String path) {
        access.ensureAvailable();
        driver.get(SiteAccess.ORIGIN.resolve(path).toString());
        access.check(driver);
    }

    protected final void follow(By locator, String destination) {
        Set<String> previousWindows = driver.getWindowHandles();
        readVisible(locator, element -> {
            center(element);
            return elementToBeClickable(element).apply(driver);
        }).click();
        ExpectedCondition<Boolean> destinationReached = urlContains(SiteAccess.ORIGIN.resolve(destination).toString());
        until(browser -> {
            if (Boolean.TRUE.equals(destinationReached.apply(browser))) {
                return true;
            }
            var newWindows = browser.getWindowHandles().stream()
                    .filter(window -> !previousWindows.contains(window)).toList();
            if (newWindows.size() == 1) {
                browser.switchTo().window(newWindows.get(0));
                access.check(browser);
            }
            return destinationReached.apply(browser);
        });
    }

    protected final void followToDetail(By locator, String destination) {
        String previousHeading = heading();
        follow(locator, destination);
        until(browser -> {
            WebElement heading = visibilityOfElementLocated(HEADING).apply(browser);
            String currentHeading = heading == null ? "" : heading.getText();
            return !currentHeading.isBlank() && !previousHeading.equals(currentHeading);
        });
    }

    public final String heading() {
        return readVisible(HEADING, WebElement::getText);
    }

    public final String path() {
        access.check(driver);
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    protected final WebElement visible(By locator) {
        return until(visibilityOfElementLocated(locator));
    }

    protected final <T> T readVisible(By locator, Function<WebElement, T> read) {
        return until(browser -> browser.findElements(locator).stream()
                .filter(WebElement::isDisplayed).findFirst().map(read).orElse(null));
    }

    protected final void center(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({ block: 'center', behavior: 'instant' });", element);
    }

    protected final <T> T until(ExpectedCondition<T> condition) {
        return wait.withMessage(condition::toString).until(browser -> {
            access.check(browser);
            return condition.apply(browser);
        });
    }

}
