package com.fieldforce.pages;

import com.fieldforce.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    // ---------- Locators ----------

    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By signInButton  = By.xpath("//button[@type='submit']");

    // Post-login: nav links appear after successful login
    private final By postLoginIndicator = By.xpath(
        "//a[contains(@href,'/attendance') or contains(@href,'/dashboard')]"
    );

    // Dashboard header (confirms successful login)
    private final By dashboardHeader = By.xpath(
        "//*[contains(normalize-space(),'Dashboard')]"
    );

    // Error popup shown when credentials are wrong:
    // "Invalid Email Id / Mobile No or Password"
    private final By loginErrorPopup = By.xpath(
        "//*[contains(normalize-space(),'Invalid Email') or "
        + "   contains(normalize-space(),'Invalid') and contains(normalize-space(),'Password') or "
        + "   contains(normalize-space(),'Invalid') and contains(normalize-space(),'Mobile')]"
    );

    // Captured error text — react-hot-toast disappears quickly so we save it during login()
    private String capturedError = "";

    // ---------- Constructor ----------

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------

    public DashboardPage login(String user, String pass) {
        capturedError = "";
        // Wait for the login form to fully render (React needs time to mount)
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));

        // Fill credentials — do NOT call clear() first; React's onChange needs key events
        visible(usernameField).sendKeys(user);
        visible(passwordField).sendKeys(pass);

        // Click Sign In
        try {
            wait.until(ExpectedConditions.elementToBeClickable(signInButton)).click();
        } catch (Exception e) {
            WebElement btn = driver.findElement(signInButton);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }

        // Wait for either successful nav OR the error popup
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(postLoginIndicator),
                ExpectedConditions.visibilityOfElementLocated(loginErrorPopup)
            ));
        } catch (Exception ignored) {}

        // Capture error message IMMEDIATELY (toast disappears in ~3 seconds)
        try {
            WebElement errorEl = driver.findElement(loginErrorPopup);
            if (errorEl.isDisplayed()) {
                capturedError = errorEl.getText().trim();
            }
        } catch (Exception ignored) {}

        return new DashboardPage(driver);
    }

    /**
     * Returns the error message text shown after invalid login.
     * Reads the captured value from login() (toast may have faded).
     */
    public String getLoginErrorMessage() {
        if (!capturedError.isEmpty()) return capturedError;
        // Try live fallback in case it's still visible
        try {
            WebElement el = driver.findElement(loginErrorPopup);
            if (el.isDisplayed()) return el.getText().trim();
        } catch (Exception ignored) {}
        return "";
    }

    /** Returns true if an invalid-credentials error was detected during login(). */
    public boolean isLoginErrorDisplayed() {
        return !getLoginErrorMessage().isEmpty();
    }

    public boolean isDashboardDisplayed() {
        WebElement el = visibleOrNull(dashboardHeader);
        return el != null && el.isDisplayed();
    }
}
