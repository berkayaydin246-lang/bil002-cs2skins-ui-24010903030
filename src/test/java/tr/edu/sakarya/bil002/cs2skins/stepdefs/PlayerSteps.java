package tr.edu.sakarya.bil002.cs2skins.stepdefs;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import tr.edu.sakarya.bil002.cs2skins.pages.Cs2PlayersPage;
import tr.edu.sakarya.bil002.cs2skins.pages.Cs2PlayersPage.Link;
import tr.edu.sakarya.bil002.cs2skins.pages.Cs2PlayersPage.PlayerRow;
import tr.edu.sakarya.bil002.cs2skins.pages.PlayerDetailPage;
import tr.edu.sakarya.bil002.cs2skins.pages.TeamPage;
import tr.edu.sakarya.bil002.cs2skins.support.DisplaySettings;
import tr.edu.sakarya.bil002.cs2skins.support.MouseSettings;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class PlayerSteps {
    private Cs2PlayersPage list;
    private PlayerDetailPage detail;
    private TeamPage team;
    private PlayerRow selected;
    private Scenario scenario;

    @Before(order = 10)
    public void bindPages(Scenario scenario) {
        var driver = BrowserHooks.driver();
        var access = BrowserHooks.access();
        list = new Cs2PlayersPage(driver, access);
        detail = new PlayerDetailPage(driver, access);
        team = new TeamPage(driver, access);
        this.scenario = scenario;
    }

    @Given("CS2 oyuncu listesi açık")
    public void openList() {
        list.open();
    }

    @Given("{string} oyuncusunun detay sayfası açık")
    public void openPlayer(String player) {
        detail.open(player);
        assertEquals(player, detail.heading(), "Detay sayfasındaki oyuncu adı");
    }

    @When("listenin {int}. sırasındaki oyuncunun detayına geçersem")
    public void followPlayer(int position) {
        select(position);
        list.follow(selected.player());
    }

    @When("listenin {int}. sırasındaki oyuncunun takım bağlantısını izlersem")
    public void followTeam(int position) {
        select(position);
        list.follow(selected.team());
    }

    @When("{string} adresindeki oyuncu sayfasını açmayı denersem")
    public void openMissingPlayer(String address) {
        detail.open(address);
    }

    @Then("listede her satırın bir oyuncu adı ve kendine ait detay bağlantısı bulunur")
    public void expectPlayerRows() {
        List<Link> players = list.players();
        scenario.log("Görünen oyuncu satırı: " + players.size());
        assertAll(
                () -> assertFalse(players.isEmpty(), "Listede en az bir oyuncu bulunmalı"),
                () -> assertEquals(list.rowCount(), players.size(), "Her satırda bir oyuncu bağlantısı"),
                () -> assertTrue(players.stream().noneMatch(player -> player.text().isBlank()), "Boş oyuncu adı"),
                () -> assertEquals(players.size(), players.stream().map(Link::url).distinct().count(),
                        "Her oyuncunun detay adresi farklı olmalı"));
    }

    @Then("açılan detay sayfası seçtiğim oyuncuya aittir")
    public void expectSelectedPlayer() {
        assertAll(
                () -> assertEquals(selected.player().text(), detail.heading(), "Detay sayfasındaki oyuncu adı"),
                () -> assertEquals(path(selected.player()), detail.path(), "Detay sayfasının adresi"),
                () -> assertTrue(detail.hasSettings(), "Detay sayfasında oyuncu ayarları bulunmalı"));
    }

    @Then("açılan sayfa listede yazan takıma aittir")
    public void expectSelectedTeam() {
        assertEquals(selected.team().text(), team.heading(), "Takım sayfasının başlığı");
    }

    @Then("takımın CS2 kadrosunda seçtiğim oyuncu yer alır")
    public void expectPlayerInRoster() {
        List<String> roster = team.cs2RosterLinks();
        assertTrue(roster.contains(selected.player().url()),
                () -> selected.player().text() + " kadroda yok. Kadro: " + roster);
    }

    @Then("sayfanın bulunamadığı bildirilir")
    public void expectNotFound() {
        assertAll(
                () -> assertEquals(404, detail.responseStatus(), "HTTP durumu"),
                () -> assertEquals("404", detail.heading(), "Bulunamadı sayfasının başlığı"));
    }

    @Then("hiçbir oyuncu ayarı gösterilmez")
    public void expectNoSettings() {
        assertFalse(detail.hasSettings(), "Olmayan oyuncu için ayar tablosu bulunmamalı");
    }

    @Then("gösterilen eDPI sayfadaki DPI ile hassasiyetin çarpımına eşittir")
    public void expectEdpiFormula() {
        MouseSettings shown = detail.mouseSettings();
        scenario.log(shown.dpi() + " × " + shown.sensitivity() + " = " + shown.expectedEdpi()
                + ", sayfada " + shown.edpi());
        assertTrue(shown.dpi().signum() > 0 && shown.sensitivity().signum() > 0, "DPI ve hassasiyet pozitif olmalı");
        assertEquals(shown.expectedEdpi(), shown.edpi(), "eDPI = DPI × hassasiyet");
    }

    @Then("gösterilen en-boy oranı sayfadaki çözünürlüğün genişlik yükseklik oranıyla uyumludur")
    public void expectAspectRatio() {
        DisplaySettings shown = detail.displaySettings();
        scenario.log(shown.width() + " / " + shown.height() + " = " + (double) shown.width() / shown.height()
                + ", sayfada " + shown.ratioWidth() + ":" + shown.ratioHeight());
        assertTrue(shown.ratioMatchesResolution(), () -> "Çözünürlük ile oran uyuşmuyor: " + shown);
    }

    @Then("detaydaki DPI, hassasiyet ve eDPI listede okuduğum değerlerle aynıdır")
    public void expectSameSettings() {
        assertEquals(selected.player().text(), detail.heading(), "Detay sayfasındaki oyuncu adı");
        MouseSettings shown = detail.mouseSettings();
        scenario.log(selected.player().text() + " liste " + selected.settings() + ", detay " + shown);
        assertTrue(shown.sameValues(selected.settings()),
                () -> "Liste " + selected.settings() + ", detay " + shown);
    }

    private void select(int position) {
        selected = list.row(position);
        scenario.log("Seçilen oyuncu: " + selected.player().text() + ", takım: " + selected.team().text());
    }

    private static String path(Link link) {
        return URI.create(link.url()).getPath();
    }
}
