package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;

public final class CollectionsPage extends Page {
    private static final By SEARCH = By.cssSelector("main input[placeholder='Search Collections…']");
    private static final By FROM_CASES = By.xpath(
            "//main//*[self::a or self::button][starts-with(normalize-space(.), 'From cases')]");
    private static final By RESULT_SUMMARY = By.xpath(
            "//main//*[not(*) and contains(normalize-space(.), 'collections · sorted by')]");
    private static final By CARDS = By.cssSelector("main a[href^='/collections/']");
    private static final By EMPTY_SUMMARY = By.xpath(
            "//main//*[not(*) and starts-with(normalize-space(.), '0 collections')]");

    public CollectionsPage(WebDriver driver, SiteAccess access) {
        super(driver, access);
    }

    public void open() {
        navigate("/collections");
        visible(SEARCH);
    }

    public boolean hasCollection(String path) {
        return visibleCards().contains(SiteAccess.ORIGIN.resolve(path).toString());
    }

    public List<String> visibleCards() {
        return until(browser -> browser.findElements(CARDS).stream()
                .filter(WebElement::isDisplayed).map(card -> card.getDomProperty("href")).toList());
    }

    public void openCollection(String path) {
        followToDetail(By.cssSelector("main a[href='" + path + "']"), path);
    }

    public void search(String query) {
        until(elementToBeClickable(SEARCH)).sendKeys(query);
        until(urlContains("q=" + URLEncoder.encode(query, StandardCharsets.UTF_8)));
        visible(SEARCH);
    }

    public void filterFromCases() {
        String previousSummary = visible(RESULT_SUMMARY).getText();
        follow(FROM_CASES, "/collections?tab=cases");
        until(browser -> browser.findElements(RESULT_SUMMARY).stream()
                .anyMatch(summary -> summary.isDisplayed() && !previousSummary.equals(summary.getText())));
    }

    public String emptySummary() {
        return visible(EMPTY_SUMMARY).getText();
    }
}
