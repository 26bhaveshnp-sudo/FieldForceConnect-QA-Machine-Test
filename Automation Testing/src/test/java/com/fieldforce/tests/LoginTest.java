package com.fieldforce.tests;

import com.fieldforce.pages.DashboardPage;
import com.fieldforce.pages.LoginPage;
import com.fieldforce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    /**
     * DataProvider — INVALID case runs FIRST, valid case runs SECOND.
     * Each row gets its own fresh browser (via @BeforeMethod / @AfterMethod in
     * BaseTest).
     *
     * Columns: username | password | expectDashboard
     */
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][] {
                // 1st run: wrong credentials → error popup must appear, dashboard must NOT open
                { ConfigReader.required("invalidUsername"), ConfigReader.required("invalidPassword"), false },
                // 2nd run: correct credentials → dashboard must open
                { ConfigReader.required("username"), ConfigReader.required("password"), true }
        };
    }

    @Test(dataProvider = "loginData", description = "Validate Login Journey — invalid credentials first, valid credentials second")
    public void testLoginJourney(String user, String pass, boolean expectDashboard) {
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboard = loginPage.login(user, pass);

        if (expectDashboard) {
            // ── Valid login ───────────────────────────────────────────────────────
            Assert.assertTrue(
                    dashboard.isDisplayed(),
                    "Dashboard should be visible after successful login.");

        } else {
            // ── Invalid login ─────────────────────────────────────────────────────
            // The app must NOT navigate to the dashboard
            Assert.assertFalse(
                    dashboard.isDisplayed(),
                    "Dashboard must NOT be visible after invalid credentials.");

            // The app must show the invalid-credentials error popup
            Assert.assertTrue(
                    loginPage.isLoginErrorDisplayed(),
                    "Error popup should appear for invalid credentials.");

            // Print popup message for reporting
            String errorMsg = loginPage.getLoginErrorMessage();
            System.out.println("[LoginTest] Invalid-login error message: \"" + errorMsg + "\"");

            // Verify the error message contains expected text
            Assert.assertTrue(
                    errorMsg.toLowerCase().contains("invalid"),
                    "Error popup message should mention 'Invalid'. Actual: \"" + errorMsg + "\"");
        }
    }
}
