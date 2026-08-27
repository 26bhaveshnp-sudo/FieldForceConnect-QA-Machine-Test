package com.fieldforce.pages;

import com.fieldforce.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CustomerPage extends BasePage {

    // ---------- Navigation ----------

    private final By myCustomersNav = By.xpath(
        "//a[contains(@class,'_navLink_') and .//span[normalize-space()='My Customers']]"
    );

    private final By myCustomerLink = By.xpath(
        "//a[contains(@href,'/customers') and .//span[normalize-space()='My Customer']]"
    );

    private final By manageButton = By.xpath(
        "//button[contains(normalize-space(),'Manage')"
        + " or .//span[normalize-space()='Manage']]"
    );

    private final By newCustomerButton = By.xpath(
        "//span[normalize-space()='New Customer']"
        + " | //*[contains(normalize-space(),'New Customer')]"
    );

    // ---------- Form fields ----------

    private final By leadName    = By.name("LeadName");
    private final By refNo       = By.name("RefNo");
    private final By personName  = By.name("PersonName");
    private final By mobile      = By.name("MobileNo");
    private final By telephone   = By.name("ContactNo");
    private final By email       = By.name("Email");
    private final By location    = By.name("PersonLocation");
    private final By pinCode     = By.name("PinCode");
    private final By website     = By.name("Website");
    private final By otherInfo   = By.name("OtherInfo");

    // Dropdown triggers
    private final By country  = By.xpath("//label[contains(normalize-space(),'Country')]/following-sibling::div");
    private final By state    = By.xpath("//label[contains(normalize-space(),'State')]/following-sibling::div");
    private final By city     = By.xpath("//label[contains(normalize-space(),'City')]/following-sibling::div");
    private final By locality = By.xpath("//label[contains(normalize-space(),'Locality')]/following-sibling::div");
    private final By source   = By.xpath("//label[contains(normalize-space(),'Customer Source')]/following-sibling::div");
    private final By stage    = By.xpath("//label[contains(normalize-space(),'Customer Stage')]/following-sibling::div");
    private final By type     = By.xpath("//label[contains(normalize-space(),'Customer Type')]/following-sibling::div");

    // File inputs
    private final By frontFile = By.xpath("(//input[@type='file'])[1]");
    private final By backFile  = By.xpath("(//input[@type='file'])[2]");

    // Save / Success
    private final By saveButton = By.xpath(
        "//button[.//span[normalize-space()='Save'] or normalize-space()='Save']"
    );

    private final By successIndicator = By.xpath(
        "//*[contains(normalize-space(),'added successfully')"
        + " or contains(normalize-space(),'Success')]"
    );

    // ---------- Constructor ----------

    public CustomerPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------

    public CustomerPage navigateToNewCustomerForm() {
        click(myCustomersNav);
        click(myCustomerLink);
        // Manage button may be covered by a toast notification — use JS click to bypass
        WebElement mgr = wait.until(ExpectedConditions.presenceOfElementLocated(manageButton));
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", mgr
        );
        click(newCustomerButton);
        return this;
    }

    public CustomerPage fillAndSaveCustomer(
            String ln, String rn, String pn,
            String mn, String tn, String em,
            String loc, String pin, String web,
            String info, String front, String back) {

        type(leadName,   ln);
        type(refNo,      rn);
        type(personName, pn);
        type(mobile,     mn);
        type(telephone,  tn);
        type(email,      em);
        type(location,   loc);
        type(website,    web);
        type(otherInfo,  info);

        selectFirst(country);
        selectFirst(state);
        selectFirst(city);
        selectFirst(locality);

        type(pinCode, pin);

        selectFirst(source);
        selectFirst(stage);
        selectFirst(type);

        visible(frontFile).sendKeys(front);
        visible(backFile).sendKeys(back);

        click(saveButton);
        return this;
    }

    public boolean isCustomerSaved() {
        WebElement el = visibleOrNull(successIndicator);
        return el != null && el.isDisplayed();
    }

    public CustomerPage refresh() {
        driver.navigate().refresh();
        return this;
    }

    public boolean isCustomerDataDisplayed(String lead, String phone) {
        try {
            By company = By.xpath(
                "//td[contains(@class,'MuiTableCell-body')]"
                + "//*[contains(normalize-space()," + xpathLiteral(lead)  + ")"
                + " or @aria-label=" + xpathLiteral(lead) + "]"
            );
            By mobileCell = By.xpath(
                "//td[contains(@class,'MuiTableCell-body')]"
                + "//*[contains(normalize-space()," + xpathLiteral(phone) + ")]"
            );
            return visible(company).isDisplayed() && visible(mobileCell).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- Private helpers ----------

    private void selectFirst(By locator) {
        click(locator);
        By options = By.xpath(
            "(//li[@role='menuitem' and not(.//input)]"
            + " | //li[not(contains(@class,'Mui-disabled')) and not(.//input)])[1]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(options)).click();
    }

    private String xpathLiteral(String v) {
        if (!v.contains("'"))  return "'" + v + "'";
        if (!v.contains("\"")) return "\"" + v + "\"";

        String[] parts = v.split("'", -1);
        StringBuilder sb = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(", \"'\", ");
            sb.append("'").append(parts[i]).append("'");
        }
        return sb.append(")").toString();
    }
}
