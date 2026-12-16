package tr.edu.sakarya.bil002.cs2skins.stepdefs;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.opentest4j.TestAbortedException;
import tr.edu.sakarya.bil002.cs2skins.support.DriverFactory;
import tr.edu.sakarya.bil002.cs2skins.support.SiteAccess;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BrowserHooks {
    private static SiteAccess access;
    private static FirefoxDriver driver;

    private Network network;

    @BeforeAll
    public static void startRun() {
        access = new SiteAccess();
    }

    @Before(order = 0)
    public void startBrowser() {
        access.ensureAvailable();
        driver = DriverFactory.create();
        network = access.observe(driver);
    }

    @After
    public void stopBrowser(Scenario scenario) {
        if (driver == null) {
            return;
        }
        try {
            if (scenario.isFailed()) {
                captureFailure(scenario);
            } else {
                checkForLateBlock(scenario);
            }
        } finally {
            try {
                if (network != null) {
                    network.close();
                }
            } finally {
                try {
                    driver.quit();
                } finally {
                    driver = null;
                }
            }
        }
    }

    static FirefoxDriver driver() {
        return driver;
    }

    static SiteAccess access() {
        return access;
    }

    private static void checkForLateBlock(Scenario scenario) {
        try {
            access.ensureAvailable();
        } catch (IllegalStateException | TestAbortedException blocked) {
            captureFailure(scenario);
            throw blocked;
        }
    }

    private static void captureFailure(Scenario scenario) {
        try {
            byte[] png = driver.getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", scenario.getName());
            Path directory = Files.createDirectories(Path.of("target", "screenshots"));
            Path file = Files.createTempFile(directory, "scenario-" + scenario.getLine() + "-", ".png");
            Files.write(file, png);
        } catch (IOException | WebDriverException error) {
            scenario.log("Ekran görüntüsü alınamadı. " + error.getMessage());
        }
    }
}
