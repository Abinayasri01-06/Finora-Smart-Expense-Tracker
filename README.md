# Finora – Smart Expense Tracker

## Project Overview

Finora is a Smart Expense Tracker web application developed using Java and Spring Boot. It helps users manage their income, expenses, budgets, categories, and financial activities efficiently.

The application provides secure authentication using JWT and allows each user to manage their personal financial information.

Finora follows a layered architecture and provides a user-friendly frontend integrated with a Spring Boot backend and MySQL database.

## Technologies Used

### Backend
- Java 17
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- Maven

### Database
- MySQL

### Frontend
- HTML
- CSS
- JavaScript
- Fetch API

### Testing
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

### Tools
- IntelliJ IDEA
- MySQL Workbench
- Postman
- Git
- GitHub

## Features

### 1. User Authentication
- User Registration
- User Login
- BCrypt Password Encryption
- JWT Authentication and Authorization
- Protected API Endpoints

### 2. Income Management
- Add Income
- View Income
- Update Income
- Delete Income
- Category-based Income Tracking

### 3. Expense Management
- Add Expense
- View Expenses
- Update Expenses
- Delete Expenses
- Category-based Expense Tracking

### 4. Budget Management
- Create Budget
- View Budgets
- View Individual Budget
- Update Budget
- Delete Budget
- Monthly Budget Tracking

### 5. Category Management
- Create Categories
- View Categories
- Update Categories
- Delete Categories

### 6. Dashboard
- Total Income
- Total Expenses
- Available Balance
- Recent Transactions
- Top Spending Category

### 7. Reports
- Monthly Income and Expense Report
- Yearly Financial Summary
- Category-wise Expense Report
- Income and Expense Comparison

### 8. Security and Validation
- BCrypt Password Hashing
- JWT Token Validation
- Expired Token Rejection
- User-level Data Authorization
- Input Validation
- Global Exception Handling
- Stateless Session Management

---

## Project Architecture

Finora follows a layered architecture using Java and Spring Boot. The application separates frontend, backend, database, and testing components to improve maintainability, security, reusability, and scalability.

### 1. Complete Project Structure

```text
SmartExpenseTracker
│
├── backend
│   │
│   └── src
│       │
│       ├── main
│       │   │
│       │   ├── java
│       │   │   └── com
│       │   │       └── expensetracker
│       │   │           │
│       │   │           ├── config
│       │   │           │   └── PasswordConfig.java
│       │   │           │
│       │   │           ├── controller
│       │   │           │   ├── BudgetController.java
│       │   │           │   ├── CategoryController.java
│       │   │           │   ├── DashboardController.java
│       │   │           │   ├── ExpenseController.java
│       │   │           │   ├── IncomeController.java
│       │   │           │   ├── ReportController.java
│       │   │           │   ├── TestController.java
│       │   │           │   └── UserController.java
│       │   │           │
│       │   │           ├── dto
│       │   │           │   ├── BudgetRequest.java
│       │   │           │   ├── BudgetResponse.java
│       │   │           │   ├── CategoryReportResponse.java
│       │   │           │   ├── CategoryRequest.java
│       │   │           │   ├── CategoryResponse.java
│       │   │           │   ├── DashboardResponse.java
│       │   │           │   ├── ExpenseRequest.java
│       │   │           │   ├── ExpenseResponse.java
│       │   │           │   ├── IncomeExpenseReportResponse.java
│       │   │           │   ├── IncomeRequest.java
│       │   │           │   ├── IncomeResponse.java
│       │   │           │   ├── LoginRequest.java
│       │   │           │   ├── LoginResponse.java
│       │   │           │   ├── MonthlyReportResponse.java
│       │   │           │   ├── RecentTransactionResponse.java
│       │   │           │   ├── RegisterRequest.java
│       │   │           │   └── YearlyReportResponse.java
│       │   │           │
│       │   │           ├── exception
│       │   │           │   └── GlobalExceptionHandler.java
│       │   │           │
│       │   │           ├── model
│       │   │           │   ├── Budget.java
│       │   │           │   ├── Category.java
│       │   │           │   ├── Expense.java
│       │   │           │   ├── Income.java
│       │   │           │   └── User.java
│       │   │           │
│       │   │           ├── repository
│       │   │           │   ├── BudgetRepository.java
│       │   │           │   ├── CategoryRepository.java
│       │   │           │   ├── ExpenseRepository.java
│       │   │           │   ├── IncomeRepository.java
│       │   │           │   └── UserRepository.java
│       │   │           │
│       │   │           ├── security
│       │   │           │   ├── CustomUserDetailsService.java
│       │   │           │   ├── JwtAuthenticationFilter.java
│       │   │           │   ├── JwtService.java
│       │   │           │   └── SecurityConfig.java
│       │   │           │
│       │   │           ├── service
│       │   │           │   ├── BudgetService.java
│       │   │           │   ├── CategoryService.java
│       │   │           │   ├── DashboardService.java
│       │   │           │   ├── ExpenseService.java
│       │   │           │   ├── IncomeService.java
│       │   │           │   ├── ReportService.java
│       │   │           │   └── UserService.java
│       │   │           │
│       │   │           └── SmartExpenseTrackerApplication.java
│       │   │
│       │   ├── resources
│       │   │   ├── static
│       │   │   │   ├── css
│       │   │   │   │   └── style.css
│       │   │   │   │
│       │   │   │   ├── js
│       │   │   │   │   ├── auth.js
│       │   │   │   │   ├── budget.js
│       │   │   │   │   ├── category.js
│       │   │   │   │   ├── dashboard.js
│       │   │   │   │   ├── expense.js
│       │   │   │   │   ├── income.js
│       │   │   │   │   └── reports.js
│       │   │   │   │
│       │   │   │   ├── budget.html
│       │   │   │   ├── category.html
│       │   │   │   ├── dashboard.html
│       │   │   │   ├── expense.html
│       │   │   │   ├── income.html
│       │   │   │   ├── intex.html
│       │   │   │   ├── login.html
│       │   │   │   ├── register.html
│       │   │   │   └── reports.html
│       │   │   │
│       │   │   ├── templates
│       │   │   │
│       │   │   └── application.properties
│       │   │
│       │   └── test
│       │       └── java
│       │           └── com
│       │               └── expensetracker
│       │                   ├── config
│       │                   ├── controller
│       │                   ├── dto
│       │                   ├── exception
│       │                   ├── integration
│       │                   ├── model
│       │                   ├── repository
│       │                   ├── security
│       │                   ├── service
│       │                   └── SmartExpenseTrackerApplicationTests.java
│       │
│       └── target
│
├── docs
│   ├── database-schema.md
│   ├── api-documentation.md
│   ├── architecture.md
│   ├── git-workflow.md
│   ├── testing-documentation.md
│   └── deployment-guide.md
│
└── README.md
```

### 2. Backend Architecture – Package Responsibilities

#### Config Package

**PasswordConfig.java**

- Configures password-related security beans.
- Provides password encoding configuration using BCrypt.

#### Controller Package

Controllers handle HTTP requests and communicate with the service layer.

| Class | Responsibility |
|---|---|
| UserController | User registration, login and authenticated user information |
| IncomeController | Income CRUD operations |
| ExpenseController | Expense CRUD operations |
| BudgetController | Budget CRUD operations |
| CategoryController | Category CRUD operations |
| DashboardController | Dashboard information |
| ReportController | Financial reports |
| TestController | Backend availability testing |

#### DTO Package

DTO stands for Data Transfer Object. These classes transfer request and response data between the frontend and backend.

| Class | Responsibility |
|---|---|
| RegisterRequest | User registration request |
| LoginRequest | User login request |
| LoginResponse | Login response |
| IncomeRequest | Income request data |
| IncomeResponse | Income response data |
| ExpenseRequest | Expense request data |
| ExpenseResponse | Expense response data |
| BudgetRequest | Budget request data |
| BudgetResponse | Budget response data |
| CategoryRequest | Category request data |
| CategoryResponse | Category response data |
| DashboardResponse | Dashboard response data |
| RecentTransactionResponse | Recent transaction information |
| MonthlyReportResponse | Monthly report information |
| YearlyReportResponse | Yearly report information |
| CategoryReportResponse | Category-wise report information |
| IncomeExpenseReportResponse | Income and expense comparison |

#### Exception Package

**GlobalExceptionHandler.java**

- Handles application exceptions globally.
- Handles validation and request-related errors.
- Provides structured error responses.

#### Model Package

These classes represent database entities.

| Class | Responsibility |
|---|---|
| User | Represents user information |
| Income | Represents income transactions |
| Expense | Represents expense transactions |
| Budget | Represents budget information |
| Category | Represents transaction categories |

#### Repository Package

Repositories interact with the MySQL database using Spring Data JPA.

| Class | Responsibility |
|---|---|
| UserRepository | User database operations |
| IncomeRepository | Income database operations |
| ExpenseRepository | Expense database operations |
| BudgetRepository | Budget database operations |
| CategoryRepository | Category database operations |

#### Security Package

This package implements JWT authentication and application security.

| Class | Responsibility |
|---|---|
| CustomUserDetailsService | Loads user details for authentication |
| JwtAuthenticationFilter | Processes JWT authentication for incoming requests |
| JwtService | Generates and validates JWT tokens |
| SecurityConfig | Configures Spring Security and API access rules |

#### Service Package

The service layer contains the business logic of the application.

| Class | Responsibility |
|---|---|
| UserService | User registration and login operations |
| IncomeService | Income business operations |
| ExpenseService | Expense business operations |
| BudgetService | Budget business operations |
| CategoryService | Category business operations |
| DashboardService | Dashboard calculations and information |
| ReportService | Financial report generation |

### 3. Frontend Architecture

The frontend is integrated into the Spring Boot application.

**Location:** `backend/src/main/resources/static/`

#### HTML Files

| File | Responsibility |
|---|---|
| intex.html | Home page |
| login.html | User login |
| register.html | User registration |
| dashboard.html | Financial dashboard |
| income.html | Income management |
| expense.html | Expense management |
| budget.html | Budget management |
| category.html | Category management |
| reports.html | Financial reports |

#### CSS

**style.css**

- Defines application styling.
- Controls layout, colors, fonts, and page appearance.

#### JavaScript Files

| File | Responsibility |
|---|---|
| auth.js | Authentication-related frontend operations |
| income.js | Income page operations |
| expense.js | Expense page operations |
| budget.js | Budget page operations |
| category.js | Category page operations |
| dashboard.js | Dashboard data handling |
| reports.js | Report data handling |

The frontend uses JavaScript Fetch API to communicate with Spring Boot REST endpoints.

### 4. Database Architecture

**Database Name:** `smart_expense_tracker`

**Database:** MySQL

#### Main Tables

- users
- incomes
- expenses
- categories
- budgets

#### Database Relationships

- One user can have multiple income records.
- One user can have multiple expense records.
- One user can have multiple budget records.
- One user can have multiple categories.
- One category can be associated with multiple income and expense records.

Spring Data JPA and Hibernate manage database operations and entity relationships.

### 5. Application Request Flow

The application follows this request-processing flow:

```text
                  USER
                    |
                    v
          FRONTEND (HTML/CSS/JS)
                    |
                    v
               FETCH API
                    |
                    v
          SPRING BOOT APPLICATION
                    |
                    v
          JWT AUTHENTICATION FILTER
                    |
                    v
               CONTROLLER
                    |
                    v
                SERVICE
                    |
                    v
               REPOSITORY
                    |
                    v
              MYSQL DATABASE
                    |
                    v
             API RESPONSE
                    |
                    v
                 FRONTEND
```

### 6. Architecture Benefits

- Separation of concerns.
- Better code organization.
- Reusable business logic.
- Easier maintenance and debugging.
- Secure API communication.
- Independent testing of application layers.
- Improved scalability and extensibility.

---

## API Endpoints

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate user |
| GET | `/api/auth/me` | Get authenticated user information |

### Income APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/incomes` | Add income |
| GET | `/api/incomes` | Get all incomes |
| GET | `/api/incomes/{id}` | Get income by ID |
| PUT | `/api/incomes/{id}` | Update income |
| DELETE | `/api/incomes/{id}` | Delete income |

### Expense APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/expenses` | Add expense |
| GET | `/api/expenses` | Get all expenses |
| GET | `/api/expenses/{id}` | Get expense by ID |
| PUT | `/api/expenses/{id}` | Update expense |
| DELETE | `/api/expenses/{id}` | Delete expense |

### Budget APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/budgets` | Create budget |
| GET | `/api/budgets` | Get all budgets |
| GET | `/api/budgets/{id}` | Get budget by ID |
| PUT | `/api/budgets/{id}` | Update budget |
| DELETE | `/api/budgets/{id}` | Delete budget |

### Category APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/categories` | Create category |
| GET | `/api/categories` | Get all categories |
| PUT | `/api/categories/{id}` | Update category |
| DELETE | `/api/categories/{id}` | Delete category |

### Dashboard API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard` | Get dashboard information |

### Reports APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports/monthly?month=12&year=2026` | Monthly report |
| GET | `/api/reports/category-wise?month=12&year=2026` | Category-wise report |
| GET | `/api/reports/yearly?year=2026` | Yearly report |
| GET | `/api/reports/income-expense?month=12&year=2026` | Income and expense comparison |

### Backend Test API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/test` | Check backend availability |

**Total API Endpoints: 28**

---

## Security

- Passwords are hashed using BCrypt.
- JWT is used for authentication.
- Protected APIs require valid JWT tokens.
- Users can access only their own financial records.
- Input validation is implemented using Jakarta Validation.
- Stateless session management is configured.
- Expired JWT tokens are rejected.
- Invalid JWT tokens are rejected.
- Global exception handling is implemented.

---

## Testing

The project includes unit, integration, and security testing.

Testing is performed using JUnit 5, Mockito, Spring Boot Test, and MockMvc.

### Testing Package Structure

**Location:** `backend/src/test/java/com/expensetracker/`

```text
test/java/com/expensetracker
│
├── config
│   └── PasswordConfigTest.java
│
├── controller
│   ├── BudgetControllerTest.java
│   ├── CategoryControllerTest.java
│   ├── DashboardControllerTest.java
│   ├── ExpenseControllerTest.java
│   ├── IncomeControllerTest.java
│   ├── ReportControllerTest.java
│   ├── TestControllerTest.java
│   └── UserControllerTest.java
│
├── dto
│   ├── CategoryReportResponseTest.java
│   ├── ExpenseValidationTest.java
│   ├── IncomeExpenseReportResponseTest.java
│   ├── MonthlyReportResponseTest.java
│   └── YearlyReportResponseTest.java
│
├── exception
│   └── GlobalExceptionHandlerTest.java
│
├── integration
│   ├── BudgetIntegrationTest.java
│   ├── CategoryIntegrationTest.java
│   ├── DashboardIntegrationTest.java
│   ├── ExpenseIntegrationTest.java
│   ├── IncomeIntegrationTest.java
│   ├── ReportIntegrationTest.java
│   └── UserRegistrationIntegrationTest.java
│
├── model
│   ├── BudgetTest.java
│   ├── CategoryTest.java
│   ├── ExpenseTest.java
│   ├── IncomeTest.java
│   └── UserTest.java
│
├── repository
│   ├── BudgetRepositoryTest.java
│   ├── CategoryRepositoryTest.java
│   ├── ExpenseRepositoryTest.java
│   ├── IncomeRepositoryTest.java
│   └── UserRepositoryTest.java
│
├── security
│   ├── CustomUserDetailsServiceTest.java
│   ├── ExpiredJwtTest.java
│   ├── JwtAuthenticationFilterTest.java
│   ├── JwtServiceTest.java
│   ├── SecurityConfigTest.java
│   ├── SecurityIntegrationTest.java
│   └── UserAuthorizationTest.java
│
├── service
│   ├── BudgetServiceTest.java
│   ├── CategoryServiceTest.java
│   ├── DashboardServiceTest.java
│   ├── ExpenseServiceTest.java
│   ├── IncomeServiceTest.java
│   ├── PasswordSecurityTest.java
│   └── UserServiceTest.java
│
└── SmartExpenseTrackerApplicationTests.java
```

### Integration Testing Results

| Module | Passed |
|---|---:|
| Registration and Login | 3 |
| Income CRUD | 5 |
| Expense CRUD | 5 |
| Budget CRUD | 5 |
| Category CRUD | 5 |
| Dashboard | 3 |
| Reports | 7 |
| **Total** | **33/33** |

### Security Testing Results

| Test Class | Passed |
|---|---:|
| Security Integration | 4 |
| Password Security | 5 |
| Expired JWT | 3 |
| User Authorization | 4 |
| Expense Validation | 7 |
| **Total** | **23/23** |

### Testing Coverage

- Unit Testing
- Controller Testing
- Service Testing
- Repository Testing
- Model Testing
- DTO Validation Testing
- Integration Testing
- JWT Authentication Testing
- Password Security Testing
- User Authorization Testing
- Exception Handling Testing

**Confirmed Integration Tests: 33/33 Passed**

**Confirmed Security Tests: 23/23 Passed**

---

## Documentation

Additional project documentation is available in the `docs` folder.

| File | Description |
|---|---|
| database-schema.md | Database tables and relationships |
| api-documentation.md | REST API documentation |
| architecture.md | Application architecture |
| git-workflow.md | Git and GitHub workflow |
| testing-documentation.md | Testing details and results |
| deployment-guide.md | Application setup and deployment guide |

---

## How to Run the Project

### Prerequisites

- Java 17
- MySQL
- IntelliJ IDEA
- Maven
- Git

### Step 1: Clone the Repository

```bash
git clone https://github.com/Abinayasri01-06/Finora-Smart-Expense-Tracker.git
```

### Step 2: Navigate to the Backend Folder

```bash
cd Finora-Smart-Expense-Tracker/backend
```

### Step 3: Create the MySQL Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE smart_expense_tracker;
```

### Step 4: Configure Database Credentials

Create `application.properties` inside:

`backend/src/main/resources/`

Configure your MySQL connection details:

- Database URL
- Database username
- Database password

### Step 5: Configure JWT Secret

Configure the `jwt.secret` property with a secure secret key.

Do not expose database passwords or JWT secrets in a public GitHub repository.

### Step 6: Run the Spring Boot Application

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux or macOS:**

```bash
./mvnw spring-boot:run
```

### Step 7: Open the Frontend

After starting the backend, open the following URL in your browser:

```text
http://localhost:8080/intex.html
```

**Backend URL:**

```text
http://localhost:8080
```

### Step 8: Run Tests

To execute all tests:

**Windows:**

```powershell
.\mvnw.cmd test
```

**Linux or macOS:**

```bash
./mvnw test
```

### Step 9: Build the Application

**Windows:**

```powershell
.\mvnw.cmd clean package
```

**Linux or macOS:**

```bash
./mvnw clean package
```

---

## Future Enhancements

- Data visualization using charts.
- Export financial reports as PDF.
- Email notifications.
- Cloud deployment.
- Advanced financial analytics.
- Additional financial management features.

---

## Developer

Developed as an academic project to demonstrate full-stack web development using Java, Spring Boot, Spring Security, JWT, MySQL, HTML, CSS, and JavaScript.
