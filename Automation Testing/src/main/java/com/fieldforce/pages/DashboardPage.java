package com.fieldforce.pages;

import com.fieldforce.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class DashboardPage extends BasePage {

    // ---------- Locators ----------

    private final By dashboardHeader = By.xpath(
        "//*[contains(normalize-space(),'Dashboard')]"
    );

    // Text-based locator is tolerant; button markup may change
    private final By punchInButton = By.xpath(
        "//*[self::button or @role='button'][contains("
        + "  translate(normalize-space(.),"
        + "  'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),"
        + "  'punch in')]"
    );

    private final By toast = By.xpath(
        "//*[@role='alert'"
        + " or contains(@class,'toast') or contains(@class,'Toast')"
        + " or contains(@class,'snackbar') or contains(@class,'Snackbar')]"
    );

    // ---------- Constructor ----------

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------

    /**
     * Returns true if the Dashboard header is displayed.
     * Safe — returns false instead of throwing if the element is not found
     * (e.g., after a failed / invalid login).
     */
    public boolean isDisplayed() {
        WebElement el = visibleOrNull(dashboardHeader);
        return el != null && el.isDisplayed();
    }

    public DashboardPage clickPunchIn() {
        click(punchInButton);
        return this;
    }

    public boolean isPunchInToastDisplayed() {
        WebElement el = visibleOrNull(toast);
        return el != null && el.isDisplayed();
    }

    public String getPunchInToastMessage() {
        return visible(toast).getText().trim();
    }
}
