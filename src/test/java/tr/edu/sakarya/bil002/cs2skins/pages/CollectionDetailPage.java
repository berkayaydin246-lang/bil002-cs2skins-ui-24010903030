package tr.edu.sakarya.bil002.cs2skins.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

public final class CollectionDetailPage extends Page {
    public CollectionDetailPage(WebDriver driver, SiteAccess access) {
        super(driver, access);
    }

    public void open(String path) {
        navigate(path);
        heading();
    }

    public String skinCardText(String skinPath) {
        return visible(card(skinPath)).getText();
    }

    public void openSkin(String skinPath) {
        followToDetail(card(skinPath), skinPath);
    }

    private By card(String skinPath) {
        return By.cssSelector("main a[href='" + skinPath + "']");
    }
}
