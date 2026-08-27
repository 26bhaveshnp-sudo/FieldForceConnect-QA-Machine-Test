# FieldForceConnect QA Machine Test

QA machine test submission covering Manual Testing, Selenium Automation, and Postman API Testing.

## Application
https://test.fieldforceconnect.com/

## Contents

- **Manual-Testing** – Test cases and field validations for Sign Up, Forgot Password, Sign in with OTP, and Login.
- **Automation** – Maven + Java + Selenium + TestNG + Page Object Model.
- **API-Testing** – Postman collection and safe example environment.

## Automation Coverage

1. Login Journey using TestNG parameterization and validation.
2. Punch In and Toast/Popup message validation.
3. Add Customer using TestNG parameterization and validation.

## API Coverage

- Environment/base URL variables
- Authentication variables
- Login with valid credentials
- Login with invalid credentials
- Add Customer
- GET/POST requests included where available in the supplied collection

## Security

Real credentials, tokens, local configuration files, Maven build output, and IDE files are excluded from version control. Use the provided example configuration/environment files and replace placeholders locally.

## Automation Execution

From the `Automation` directory:

```bash
mvn clean test
```
