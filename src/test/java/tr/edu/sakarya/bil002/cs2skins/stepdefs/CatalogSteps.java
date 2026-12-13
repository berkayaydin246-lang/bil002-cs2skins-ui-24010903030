package tr.edu.sakarya.bil002.cs2skins.stepdefs;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import tr.edu.sakarya.bil002.cs2skins.pages.CollectionDetailPage;
import tr.edu.sakarya.bil002.cs2skins.pages.CollectionsPage;
import tr.edu.sakarya.bil002.cs2skins.pages.SkinDetailPage;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class CatalogSteps {
    private static final Map<String, String> COLLECTION_PATHS = Map.of(
            "The Anubis Collection", "/collections/anubis",
            "The 2021 Dust 2 Collection", "/collections/2021-dust-2",
            "The Cobblestone Collection", "/collections/cobblestone"
    );
    private static final Map<String, String> SKIN_PATHS = Map.of(
            "Black Nile", "/weapons/awp/black-nile",
            "Gold Arabesque", "/weapons/ak-47/gold-arabesque",
            "Dragon Lore", "/weapons/awp/dragon-lore"
    );

    private CollectionsPage catalog;
    private CollectionDetailPage collection;
    private SkinDetailPage skin;
    private Scenario scenario;

    @Before(order = 10)
    public void bindPages(Scenario scenario) {
        var driver = BrowserHooks.driver();
        var access = BrowserHooks.access();
        catalog = new CollectionsPage(driver, access);
        collection = new CollectionDetailPage(driver, access);
        skin = new SkinDetailPage(driver, access);
        this.scenario = scenario;
    }

    @Given("koleksiyon kataloğu açık")
    public void openCatalog() {
        catalog.open();
    }

    @Given("{string} koleksiyon detayı açık")
    public void openCollectionFixture(String name) {
        collection.open(COLLECTION_PATHS.get(name));
    }

    @Given("{string} skin detayı açık")
    public void openSkinFixture(String name) {
        skin.open(SKIN_PATHS.get(name));
    }

    @When("katalogdan {string} koleksiyonunu açarsam")
    public void openCollection(String name) {
        catalog.openCollection(COLLECTION_PATHS.get(name));
    }

    @When("{string} koleksiyon adını ararsam")
    public void search(String query) {
        catalog.search(query);
    }

    @When("From cases filtresini seçersem")
    public void filterFromCases() {
        catalog.filterFromCases();
    }

    @When("koleksiyondan {string} skinini açarsam")
    public void openSkin(String name) {
        collection.openSkin(SKIN_PATHS.get(name));
    }

    @When("skin detayındaki {string} koleksiyon bağlantısını izlersem")
    public void followCollection(String name) {
        String path = COLLECTION_PATHS.get(name);
        assertTrue(skin.collectionLinkText().contains(name), "Skin üzerindeki koleksiyon adı");
        assertEquals(SiteAccess.ORIGIN.resolve(path).toString(), skin.collectionLinkUrl(), "Koleksiyon bağlantısı");
        skin.openCollection(path, scenario::log);
    }

    @Then("{string} koleksiyonunun detayını görürüm")
    public void expectCollectionDetail(String name) {
        assertEquals(name, collection.heading(), "Koleksiyon detayı başlığı");
        assertEquals(COLLECTION_PATHS.get(name), collection.path(), "Koleksiyon detay adresi");
    }

    @Then("katalogda {string} koleksiyon kartı görünür")
    public void expectCollectionCard(String name) {
        assertTrue(catalog.hasCollection(COLLECTION_PATHS.get(name)), "Katalogda bulunması gereken kart: " + name);
    }

    @Then("katalogda {string} koleksiyon kartı görünmez")
    public void expectExcludedCard(String name) {
        assertFalse(catalog.hasCollection(COLLECTION_PATHS.get(name)), "Filtre veya arama dışında kalan kart: " + name);
    }

    @Then("sonuç özeti sıfır koleksiyon gösterir")
    public void expectNoCollections() {
        assertTrue(catalog.emptySummary().startsWith("0 collections"), "Sıfır sonuç özeti");
        assertEquals(0, catalog.visibleCards().size(), "Görünür koleksiyon kartı sayısı");
    }

    @Then("koleksiyonda {string} skin kartı görünür")
    public void expectSkinCard(String name) {
        assertTrue(collection.skinCardText(SKIN_PATHS.get(name)).contains(name), "Koleksiyondaki skin: " + name);
    }

    @Then("koleksiyondaki {string} skin kartının nadirliği {string} olur")
    public void expectSkinCardRarity(String name, String rarity) {
        String card = collection.skinCardText(SKIN_PATHS.get(name));
        assertTrue(card.contains(name), "Kartın skin adı: " + name);
        Pattern badge = Pattern.compile("\\b" + Pattern.quote(rarity) + "\\b", Pattern.CASE_INSENSITIVE);
        assertTrue(badge.matcher(card).find(), () -> "Beklenen nadirlik: " + rarity + ", kart: " + card);
    }

    @Then("{string} skin detayında {string} başlığı ve {string} nadirliği görünür")
    public void expectSkinDetail(String name, String title, String rarity) {
        assertEquals(title, skin.heading(), "Skin detayı başlığı");
        assertEquals(SKIN_PATHS.get(name), skin.path(), "Skin detay adresi");
        assertEquals(rarity, skin.rarity(), "Skin özeti nadirliği");
    }
}
