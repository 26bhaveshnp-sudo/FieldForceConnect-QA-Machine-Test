package com.fieldforce.tests;

import com.fieldforce.pages.CustomerPage;
import com.fieldforce.pages.LoginPage;
import com.fieldforce.utils.ConfigReader;
import java.io.File;
import java.nio.file.Paths;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AddCustomerTest extends BaseTest {

    @DataProvider(name = "customerData")
    public Object[][] customerData() {
        String resourceDir = Paths.get("src", "test", "resources")
                                  .toAbsolutePath()
                                  .toString();
        return new Object[][] {
            {
                "Acme Corporation",          // Lead / Company name
                "REF9988",                   // Reference number
                "Bhavesh Patil",             // Contact person
                "9823113186",                // Mobile
                "02025458900",               // Telephone
                "26bhaveshnp@gmail.com",     // Email
                "Pune",                      // Location
                "411005",                    // Pin code
                "https://acme.com",          // Website
                "New Lead Entry",            // Other info
                resourceDir + File.separator + "Test1.jpg",
                resourceDir + File.separator + "Test2.jpg"
            }
        };
    }

    @Test(
        dataProvider = "customerData",
        description  = "Add Customer using TestNG parameterization and validate"
    )
    public void testAddCustomerJourney(
            String lead,   String ref,    String person,
            String mobile, String tel,    String email,
            String loc,    String pin,    String website,
            String info,   String front,  String back) {

        // Step 1 – Login
        new LoginPage(driver).login(
            ConfigReader.required("username"),
            ConfigReader.required("password")
        );

        // Step 2 – Navigate to New Customer form and fill it
        CustomerPage customerPage = new CustomerPage(driver)
                .navigateToNewCustomerForm()
                .fillAndSaveCustomer(
                    lead, ref, person, mobile,
                    tel, email, loc, pin, website,
                    info, front, back
                );

        // Step 3 – Assert customer was saved
        Assert.assertTrue(
            customerPage.isCustomerSaved(),
            "Customer record was not saved successfully."
        );

        // Step 4 – Refresh and assert data appears in the list
        customerPage.refresh();

        Assert.assertTrue(
            customerPage.isCustomerDataDisplayed(lead, mobile),
            "Customer data was not displayed in the table after refresh."
        );
    }
}
