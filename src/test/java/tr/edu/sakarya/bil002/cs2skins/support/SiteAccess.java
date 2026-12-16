package tr.edu.sakarya.bil002.cs2skins.support;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.opentest4j.TestAbortedException;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class SiteAccess {
    public static final URI ORIGIN = URI.create("https://prosettings.net/");
    private static final List<String> CHALLENGE_TEXT = List.of(
            "access denied", "just a moment", "verify you are human", "checking your browser",
            "too many requests", "complete the security check", "confirm you are human",
            "enable javascript and cookies to continue", "request blocked", "captcha"
    );

    private final AtomicReference<String> stopReason = new AtomicReference<>();
    private final AtomicBoolean reported = new AtomicBoolean();

    public Network observe(WebDriver driver) {
        var network = new Network(driver);
        try {
            network.onResponseStarted(event -> {
                var response = event.getResponseData();
                int status = response.getStatus();
                if (status == 403 || status == 429) {
                    URI uri = URI.create(response.getUrl());
                    if (ORIGIN.getHost().equalsIgnoreCase(uri.getHost())) {
                        stopReason.compareAndSet(null, "HTTP " + status + " " + uri.getPath());
                    }
                }
            });
            return network;
        } catch (RuntimeException error) {
            network.close();
            throw error;
        }
    }

    public void check(WebDriver driver) {
        ensureAvailable();
        var page = (Map<?, ?>) ((JavascriptExecutor) driver).executeScript("""
                return {
                  status: performance.getEntriesByType('navigation')[0]?.responseStatus ?? 0,
                  title: document.title ?? '',
                  prefix: (document.body?.innerText ?? '').slice(0, 450)
                };
                """);
        int status = ((Number) page.get("status")).intValue();
        if (status == 403 || status == 429) {
            stopReason.compareAndSet(null, "HTTP " + status + " " + URI.create(driver.getCurrentUrl()).getPath());
        }
        String text = (page.get("title") + " " + page.get("prefix")).toLowerCase(Locale.ROOT);
        if (CHALLENGE_TEXT.stream().anyMatch(text::contains)) {
            stopReason.compareAndSet(null, "Tarayıcıda erişim doğrulaması veya bot engeli görüldü.");
        }
        ensureAvailable();
    }

    /** Engel görülürse ilk vaka hata verir, sonraki vakalar siteye gitmeden atlanır. Koşu yeşil görünmez. */
    public void ensureAvailable() {
        String reason = stopReason.get();
        if (reason == null) {
            return;
        }
        String message = "Canlı koşu durduruldu. " + reason;
        if (reported.compareAndSet(false, true)) {
            throw new IllegalStateException(message);
        }
        throw new TestAbortedException(message);
    }
}
