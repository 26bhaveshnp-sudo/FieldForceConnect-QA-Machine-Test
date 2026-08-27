package com.fieldforce.tests;

import com.fieldforce.utils.ConfigReader;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();

        // ── Stability flags ─────────────────────────────────────────────────
        options.addArguments("--disable-notifications");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");

        // ── Stop autofill / password manager completely ──────────────────────
        // This prevents Chrome from filling "bhave" or saved passwords into fields
        options.addArguments("--disable-features=AutofillAddressUserPerception");
        options.addArguments("--disable-features=AutofillKeyword");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);           // no password manager
        prefs.put("profile.password_manager_enabled", false);     // no password saving prompt
        prefs.put("autofill.profile_enabled", false);             // no address autofill
        prefs.put("autofill.credit_card_enabled", false);         // no card autofill
        prefs.put("profile.default_content_setting_values.geolocation", 1); // auto-allow location
        options.setExperimentalOption("prefs", prefs);

        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));

        driver.get(ConfigReader.get("baseUrl"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try { driver.quit(); } catch (Exception ignored) {}
        }
    }
}
