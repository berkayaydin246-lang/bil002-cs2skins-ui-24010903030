package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.util.function.Consumer;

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
        return visible(RARITY).getText();
    }

    public String collectionLinkText() {
        return visible(COLLECTION_LINK).getText();
    }

    public String collectionLinkUrl() {
        return visible(COLLECTION_LINK).getDomProperty("href");
    }

    public void openCollection(String path, Consumer<String> record) {
        var link = visible(COLLECTION_LINK);
        var javascript = (JavascriptExecutor) driver;
        javascript.executeScript("arguments[0].scrollIntoView({ block: 'center', behavior: 'instant' });", link);
        Object hit = javascript.executeScript("""
                const link = arguments[0];
                const box = link.getBoundingClientRect();
                const hit = document.elementFromPoint(box.x + box.width / 2, box.y + box.height / 2);
                return hit && link.contains(hit) ? 'link' : (hit?.tagName ?? 'outside viewport');
                """, link);
        record.accept("REL-03 before click: href=" + link.getDomAttribute("href")
                + ", target=" + link.getDomAttribute("target") + ", center=" + hit
                + ", windows=" + driver.getWindowHandles().size());
        try {
            followToDetail(COLLECTION_LINK, path);
        } finally {
            record.accept("REL-03 after click: path=" + java.net.URI.create(driver.getCurrentUrl()).getPath()
                    + ", windows=" + driver.getWindowHandles().size());
        }
    }
}
