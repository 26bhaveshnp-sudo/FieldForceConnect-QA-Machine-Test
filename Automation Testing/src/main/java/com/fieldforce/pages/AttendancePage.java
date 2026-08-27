package com.fieldforce.pages;

import com.fieldforce.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;

/**
 * Page Object – Attendance → Update Timesheet (Add New entry).
 */
public class AttendancePage extends BasePage {

    // ---------- Navigation ----------
    private final By attendanceNavLink = By.xpath(
        "//a[contains(@href,'/attendance') and .//span[normalize-space()='Attendance']]"
    );

    // ---------- Toolbar ----------
    private final By addNewButton = By.xpath(
        "//button[@aria-label='Add New Claims']"
        + " | //button[normalize-space()='Add New' or .//span[normalize-space()='Add New']]"
    );

    // ---------- Dialog ----------
    private final By dialogContent = By.xpath("//*[contains(@class,'MuiDialogContent-root')]");

    // ---------- Date picker calendar icon buttons ----------
    private final By punchInDateIcon = By.xpath(
        "//label[contains(normalize-space(),'Punch In Date')]"
        + "/following::button[contains(@aria-label,'Choose date') or contains(@class,'MuiIconButton')][1]"
    );
    private final By punchOutDateIcon = By.xpath(
        "//label[contains(normalize-space(),'Punch Out Date')]"
        + "/following::button[contains(@aria-label,'Choose date') or contains(@class,'MuiIconButton')][1]"
    );

    // Today in the calendar
    private final By calendarToday = By.xpath(
        "//button[contains(@class,'MuiPickersDay-today')]"
        + " | //button[@aria-current='date']"
        + " | //button[contains(@class,'Mui-selected') and contains(@class,'MuiPickersDay')]"
    );

    // ---------- Time picker clock icon buttons ----------
    private final By punchInClockIcon = By.xpath(
        "//label[contains(normalize-space(),'Punch In Time')]"
        + "/following::button[contains(@class,'MuiIconButton')][1]"
    );
    private final By punchOutClockIcon = By.xpath(
        "//label[contains(normalize-space(),'Punch Out Time')]"
        + "/following::button[contains(@class,'MuiIconButton')][1]"
    );

    // ---------- Time picker DOM elements (From Exact User Provided HTML) ----------
    private final By hhInput = By.xpath("//input[@placeholder='HH']");
    private final By mmInput = By.xpath("//input[@placeholder='MM']");

    // Toggle button for AM/PM (contains text "AM" or "PM")
    private final By amPmToggleBtn = By.xpath(
        "//button[contains(@class,'MuiButton-outlined') and (normalize-space()='AM' or normalize-space()='PM')]"
    );

    // Done button inside time picker
    private final By timePickerDoneBtn = By.xpath("//button[normalize-space()='Done']");

    // ---------- Save / Toast ----------
    private final By saveButton = By.xpath(
        "//button[contains(@class,'MuiButton-contained')]"
        + "[.//span[normalize-space()='Save'] or normalize-space()='Save']"
        + "[not(@disabled)]"
    );

    private final By toast = By.xpath(
        "//*[@role='alert' or @role='status']"
        + " | //*[@aria-live='polite' or @aria-live='assertive']"
        + " | //*[contains(@class,'toast') or contains(@class,'Toast')]"
        + " | //*[contains(@class,'snackbar') or contains(@class,'Snackbar')]"
        + " | //*[contains(@class,'Toastify') or contains(@class,'notistack')]"
    );

    // ---------- Constructor ----------
    public AttendancePage(WebDriver driver) {
        super(driver);
    }

    // ---------- Public API ----------

    public AttendancePage navigateToAttendance() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(attendanceNavLink)).click();
        } catch (Exception e) {
            String base = com.fieldforce.utils.ConfigReader.get("baseUrl")
                .replaceAll("/auth.*", "").replaceAll("/$", "");
            driver.get(base + "/attendance");
        }
        wait.until(ExpectedConditions.presenceOfElementLocated(addNewButton));
        return this;
    }

    public AttendancePage clickAddNew() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(addNewButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addNewButton)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(dialogContent));
        return this;
    }

    /**
     * Fills today's date for Punch In and Punch Out,
     * sets Punch In Time = 10:00 AM, Punch Out Time = 06:00 PM.
     */
    public AttendancePage fillTodaysPunchInOut() {
        // Punch In Date
        selectTodayInCalendar(punchInDateIcon);

        // Punch In Time — 10:00 AM
        setTimeDirectly(punchInClockIcon, "10", "00", false);

        // Punch Out Date
        selectTodayInCalendar(punchOutDateIcon);

        // Punch Out Time — 06:00 PM
        setTimeDirectly(punchOutClockIcon, "06", "00", true);

        return this;
    }

    public AttendancePage save() {
        click(saveButton);
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        return this;
    }

    public boolean isToastDisplayed() {
        WebElement el = visibleOrNull(toast);
        return el != null && el.isDisplayed();
    }

    public String getToastMessage() {
        WebElement el = visibleOrNull(toast);
        return el != null ? el.getText().trim() : "";
    }

    // ---------- Private helpers ----------

    private void selectTodayInCalendar(By calendarIconBy) {
        click(calendarIconBy);
        try { Thread.sleep(400); } catch (InterruptedException ignored) {}

        try {
            wait.until(ExpectedConditions.elementToBeClickable(calendarToday)).click();
        } catch (Exception e) {
            int day = LocalDate.now().getDayOfMonth();
            click(By.xpath(
                "//button[contains(@class,'MuiPickersDay')][normalize-space()='" + day + "']"
            ));
        }
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
    }

    /**
     * Directly types into the HH and MM inputs (`<input placeholder="HH">` and `<input placeholder="MM">`)
     * and toggles the AM/PM button as per exact HTML provided.
     */
    private void setTimeDirectly(By clockIconBy, String hhStr, String mmStr, boolean targetIsPm) {
        click(clockIconBy);
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        // Wait for time picker inputs to be visible
        WebElement hh = wait.until(ExpectedConditions.visibilityOfElementLocated(hhInput));
        WebElement mm = visible(mmInput);

        // Set HH value
        hh.click();
        hh.sendKeys(Keys.CONTROL + "a");
        hh.sendKeys(Keys.BACK_SPACE);
        hh.sendKeys(hhStr);

        // Set MM value
        mm.click();
        mm.sendKeys(Keys.CONTROL + "a");
        mm.sendKeys(Keys.BACK_SPACE);
        mm.sendKeys(mmStr);

        // Handle AM / PM Toggle button
        try {
            WebElement toggle = driver.findElement(amPmToggleBtn);
            String currentText = toggle.getText().trim();
            boolean currentlyPm = "PM".equalsIgnoreCase(currentText);

            if (currentlyPm != targetIsPm) {
                toggle.click();
            }
        } catch (Exception e) {
            System.err.println("[AttendancePage] Error toggling AM/PM: " + e.getMessage());
        }

        // Click Done button
        try {
            wait.until(ExpectedConditions.elementToBeClickable(timePickerDoneBtn)).click();
        } catch (Exception e) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        }
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
    }
}
