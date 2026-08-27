package com.fieldforce.base;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** Wait until element is visible, then return it. */
    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait until element is visible; return null (no exception) if it never appears. */
    protected WebElement visibleOrNull(By locator) {
        try {
            return visible(locator);
        } catch (Exception e) {
            return null;
        }
    }

    /** Wait until element is clickable, then return it. */
    protected WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Clickable click. */
    protected void click(By locator) {
        clickable(locator).click();
    }

    /** JavaScript click – bypasses overlay / animation issues. */
    protected void jsClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    /** Clear + send keys. */
    protected void type(By locator, String value) {
        WebElement e = visible(locator);
        e.clear();
        e.sendKeys(value);
    }
}
