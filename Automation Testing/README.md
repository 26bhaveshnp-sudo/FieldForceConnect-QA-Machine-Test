# FieldForceConnect QA Automation

Selenium + Java + TestNG + Maven automation for the FieldForceConnect QA machine test.

## Assignment Coverage

- **Login Journey** – TestNG `@DataProvider` parameterization with valid and invalid credentials.
- **Punch In / Punch Out** – Attendance → Add New flow with Toast/Popup validation.
- **Add Customer** – TestNG `@DataProvider` parameterization, save validation, and customer table validation.

## Framework

- Java 11
- Selenium WebDriver 4.25.0
- TestNG 7.9.0
- Maven
- Page Object Model (POM)
- Centralized explicit waits in `BasePage`

## Project Structure

```text
src/
├── main/java/com/fieldforce/
│   ├── base/BasePage.java
│   ├── pages/
│   │   ├── LoginPage.java
│   │   ├── DashboardPage.java
│   │   ├── CustomerPage.java
│   │   └── AttendancePage.java
│   └── utils/ConfigReader.java
└── test/
    ├── java/com/fieldforce/tests/
    │   ├── BaseTest.java
    │   ├── LoginTest.java
    │   ├── PunchInTest.java
    │   └── AddCustomerTest.java
    └── resources/
        ├── config.properties.example
        ├── Test1.jpg
        └── Test2.jpg
```

## Setup

1. Copy:
   `src/test/resources/config.properties.example`
   to:
   `src/test/resources/config.properties`
2. Enter your own test credentials locally.
3. Set `punchInSuccessMessage` to the exact success toast shown by the application.
4. Do **not** commit `config.properties`.

## Run

From the project root:

```bash
mvn clean test
```

Or execute `testng.xml` from Eclipse/IntelliJ.

## Security

Real credentials are intentionally excluded from this repository. Never commit passwords, OTPs, authentication tokens, cookies, customer PII, or machine-specific absolute file paths.
