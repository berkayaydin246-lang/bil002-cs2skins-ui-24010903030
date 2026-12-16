package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.util.List;

/** Takım sayfası: takım adı ve CS2 kadrosu. */
public final class TeamPage extends Page {
    private static final By CS2_ROSTER = By.xpath(
            "//h2[normalize-space()='CS2 Player Roster']/ancestor::section[1]//h4/a[contains(@href, '/players/')]");

    public TeamPage(WebDriver driver, SiteAccess access) {
        super(driver, access);
    }

    public List<String> cs2RosterLinks() {
        return until(browser -> {
            List<String> links = browser.findElements(CS2_ROSTER).stream()
                    .filter(WebElement::isDisplayed).map(link -> link.getDomProperty("href")).toList();
            return links.isEmpty() ? null : links;
        });
    }
}
