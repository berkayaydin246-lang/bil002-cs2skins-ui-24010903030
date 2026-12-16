package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import tr.edu.sakarya.bil002.cs2skins.support.MouseSettings;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.util.List;

/** CS2 oyuncu listesi: satırlar, oyuncu ve takım bağlantıları, fare ayarı sütunları. */
public final class Cs2PlayersPage extends Page {
    private static final String TABLE = "#pro-list-table";
    private static final By HEADERS = By.cssSelector(TABLE + " thead th");
    private static final By ROWS = By.cssSelector(TABLE + " tbody tr");
    private static final By PLAYER_LINK = By.cssSelector(".name a[href*='/players/']");
    private static final By TEAM_LINK = By.cssSelector("a[href*='/teams/']");
    private static final By CELLS = By.tagName("td");

    public Cs2PlayersPage(WebDriver driver, SiteAccess access) {
        super(driver, access);
    }

    public void open() {
        navigate("/lists/cs2/");
        until(browser -> !browser.findElements(ROWS).isEmpty());
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    public List<Link> players() {
        return until(browser -> browser.findElements(ROWS).stream()
                .flatMap(row -> row.findElements(PLAYER_LINK).stream()).map(Cs2PlayersPage::link).toList());
    }

    /** Sırası verilen satırı, sütun yerlerini tablo başlıklarından bularak okur. */
    public PlayerRow row(int position) {
        return until(browser -> {
            List<String> headers = browser.findElements(HEADERS).stream().map(Cs2PlayersPage::content).toList();
            WebElement row = browser.findElements(ROWS).get(position - 1);
            List<WebElement> cells = row.findElements(CELLS);
            return new PlayerRow(
                    link(row.findElement(PLAYER_LINK)),
                    link(row.findElement(TEAM_LINK)),
                    MouseSettings.parse(
                            content(cells.get(headers.indexOf("DPI"))),
                            content(cells.get(headers.indexOf("Sens"))),
                            content(cells.get(headers.indexOf("eDPI")))));
        });
    }

    public void follow(Link link) {
        follow(By.cssSelector(TABLE + " tbody a[href='" + link.url() + "']"), link.url());
    }

    private static Link link(WebElement element) {
        return new Link(element.getText().trim(), element.getDomProperty("href"));
    }

    private static String content(WebElement element) {
        return element.getDomProperty("textContent").trim();
    }

    public record Link(String text, String url) {
    }

    public record PlayerRow(Link player, Link team, MouseSettings settings) {
    }
}
