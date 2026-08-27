# FieldForceConnect API Testing

## Scope
- Environment and base URL
- Authentication variables
- Login with valid credentials
- Login with invalid credentials
- Add Customer using variables
- Response assertions
- GET API placeholder for the actual endpoint identified from Network

## Endpoints identified
### Login
POST `{{base_url}}/api/account/authenticate`

### Add Customer
POST `{{base_url}}/api/CRM/Lead`

## Execution
1. Import the collection.
2. Import `FieldForce_Test_Env.example.json`.
3. Select the environment.
4. Replace `YOUR_USERNAME` and `YOUR_PASSWORD` locally.
5. Run valid Login; token is saved as `auth_token`.
6. Run Add Customer.
7. Identify and replace the GET placeholder with the real GET endpoint from Chrome DevTools.

## Security
Real credentials are intentionally excluded. Never commit passwords, tokens, cookies, or other secrets.
