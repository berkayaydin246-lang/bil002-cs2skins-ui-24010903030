package tr.edu.sakarya.bil002.cs2skins.support;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.GeckoDriverService;

import java.io.File;
import java.time.Duration;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static FirefoxDriver create() {
        var options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.setAcceptInsecureCerts(false);
        options.setCapability("webSocketUrl", true);
        options.addPreference("intl.accept_languages", "en-US,en");
        if (Boolean.parseBoolean(System.getProperty("ui.headless", "true"))) {
            options.addArguments("-headless");
        }
        String browserPath = System.getenv("FIREFOX_BINARY");
        if (browserPath != null && !browserPath.isBlank()) {
            options.setBinary(browserPath);
        }

        var service = new GeckoDriverService.Builder();
        String driverPath = System.getenv("GECKODRIVER_PATH");
        if (driverPath != null && !driverPath.isBlank()) {
            service.usingDriverExecutable(new File(driverPath));
        }

        var driver = new FirefoxDriver(service.build(), options);
        try {
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(25));
            driver.manage().window().setSize(new Dimension(1360, 960));
            return driver;
        } catch (RuntimeException error) {
            try {
                driver.quit();
            } catch (RuntimeException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            throw error;
        }
    }
}
