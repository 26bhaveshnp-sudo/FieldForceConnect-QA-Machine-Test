package com.fieldforce.tests;

import com.fieldforce.pages.AttendancePage;
import com.fieldforce.pages.DashboardPage;
import com.fieldforce.pages.LoginPage;
import com.fieldforce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * PunchInTest – verifies that submitting a new Punch-In / Punch-Out entry
 * via Attendance → Add New produces a visible success toast/popup.
 *
 * Note: The dashboard shows "Punched In" status only, there is no standalone
 * "Punch In" button on the dashboard. Punch-In is recorded via the
 * Attendance → Add New form (same flow as UpdateTimesheetTest).
 */
public class PunchInTest extends BaseTest {

    @Test(description = "Verify that adding a Punch-In/Out entry shows a success toast")
    public void testPunchInToastMessage() {

        // Step 1 – Login and verify dashboard is visible
        DashboardPage dashboard = new LoginPage(driver)
                .login(
                    ConfigReader.required("username"),
                    ConfigReader.required("password")
                );
        Assert.assertTrue(
            dashboard.isDisplayed(),
            "Dashboard should be displayed after login."
        );

        // Step 2 – Navigate to Attendance, open Add New dialog, fill form, save
        AttendancePage attendance = new AttendancePage(driver)
                .navigateToAttendance()
                .clickAddNew()
                .fillTodaysPunchInOut()
                .save();

        // Step 3 – Verify toast/popup is displayed
        Assert.assertTrue(
            attendance.isToastDisplayed(),
            "A toast/popup should appear after saving the Punch-In/Out entry."
        );

        // Step 4 – Verify the exact expected toast message
        String actualMessage = attendance.getToastMessage();
        String expectedMessage = ConfigReader.required("punchInSuccessMessage");

        System.out.println("[PunchInTest] Expected toast: \"" + expectedMessage + "\"");
        System.out.println("[PunchInTest] Actual toast:   \"" + actualMessage + "\"");

        Assert.assertEquals(
            actualMessage,
            expectedMessage,
            "Unexpected Punch In toast message."
        );
    }
}
