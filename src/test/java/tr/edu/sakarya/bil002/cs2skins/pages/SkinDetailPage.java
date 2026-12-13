package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.util.function.Consumer;
import java.net.URI;

public final class SkinDetailPage extends Page {
    private static final By RARITY = By.xpath("//main//dt[normalize-space()='Rarity']/following-sibling::dd[1]");
    private static final By COLLECTION_LINK = By.xpath(
            "//main//dt[normalize-space()='Collection']/following-sibling::dd[1]//a[@href]");

    public SkinDetailPage(WebDriver driver, SiteAccess access) {
        super(driver, access);
    }

    public void open(String path) {
        navigate(path);
        heading();
    }

    public String rarity() {
        return readVisible(RARITY, WebElement::getText);
    }

    public String collectionLinkText() {
        return readVisible(COLLECTION_LINK, WebElement::getText);
    }

    public String collectionLinkUrl() {
        return readVisible(COLLECTION_LINK, link -> link.getDomProperty("href"));
    }

    public void openCollection(String path, Consumer<String> record) {
        var javascript = (JavascriptExecutor) driver;
        Object snapshot = readVisible(COLLECTION_LINK, link -> javascript.executeScript("""
                const link = arguments[0];
                link.scrollIntoView({ block: 'center', behavior: 'instant' });
                const box = link.getBoundingClientRect();
                const hit = document.elementFromPoint(box.x + box.width / 2, box.y + box.height / 2);
                return 'href=' + link.getAttribute('href') + ', target=' + link.getAttribute('target')
                    + ', center=' + (hit && link.contains(hit) ? 'link' : (hit?.tagName ?? 'outside viewport'));
                """, link));
        record.accept("REL-03 before click: " + snapshot + ", windows=" + driver.getWindowHandles().size());
        try {
            followToDetail(COLLECTION_LINK, path);
        } finally {
            record.accept("REL-03 after click: path=" + URI.create(driver.getCurrentUrl()).getPath()
                    + ", windows=" + driver.getWindowHandles().size());
        }
    }
}
