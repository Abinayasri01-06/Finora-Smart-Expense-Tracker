
# Finora – Testing Documentation

## 1. Introduction

Testing is performed to verify the correctness, reliability and security of the Finora Smart Expense Tracker application.

## 2. Testing Types

### 2.1 Unit Testing

Unit testing verifies individual application components.

### 2.2 Integration Testing

Integration testing verifies the interaction between controllers, services, repositories and the database.

### 2.3 Security Testing

Security testing verifies JWT authentication, password encryption, authorization and input validation.

## 3. Integration Test Results

| Module | Test Cases Passed |
|---|---:|
| Registration and Login | 3 |
| Income CRUD | 5 |
| Expense CRUD | 5 |
| Budget CRUD | 5 |
| Category CRUD | 5 |
| Dashboard | 3 |
| Reports | 7 |
| **Total** | **33** |

## 4. Security Test Results

| Test Class | Test Cases Passed |
|---|---:|
| SecurityIntegrationTest | 4 |
| PasswordSecurityTest | 5 |
| ExpiredJwtTest | 3 |
| UserAuthorizationTest | 4 |
| ExpenseValidationTest | 7 |
| **Total** | **23** |

## 5. Security Scenarios Tested

- Valid JWT authentication.
- Missing JWT token rejection.
- Invalid JWT token rejection.
- Expired JWT token rejection.
- BCrypt password hashing.
- Correct and incorrect password verification.
- User data isolation.
- Unauthorized access prevention.
- Input validation.

## 6. Test Execution

Run the following command from the backend directory:

```bash
.\mvnw.cmd test
```

## 7. Conclusion

The integration and security test suites completed successfully.

- Integration tests: 33/33 passed.
- Security tests: 23/23 passed.

These tests help verify the application's functionality and security.
