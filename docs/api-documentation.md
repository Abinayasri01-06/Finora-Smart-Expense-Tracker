
# Finora – API Documentation

## 1. Base URL

```text
http://localhost:8080
```

## 2. Authentication APIs

### 2.1 User Registration

- **Endpoint:** `/api/auth/register`
- **Method:** POST
- **Authentication:** Not required
- **Description:** Registers a new user.

**Request Body:**

```json
{
  "name": "John",
  "email": "john@gmail.com",
  "password": "John@123"
}
```

**Success Response:**

- Status: `201 Created`

```text
User registered successfully!
```

### 2.2 User Login

- **Endpoint:** `/api/auth/login`
- **Method:** POST
- **Authentication:** Not required
- **Description:** Authenticates the user and returns a JWT token.

**Request Body:**

```json
{
  "email": "john@gmail.com",
  "password": "John@123"
}
```

**Success Response:**

- Status: `200 OK`

```json
{
  "token": "your-jwt-token"
}
```

*Note: Actual response fields depend on LoginResponse.java.*

### 2.3 Get Current Authenticated User

- **Endpoint:** `/api/auth/me`
- **Method:** GET
- **Authentication:** Required (JWT)

**Request Header:**

```text
Authorization: Bearer <JWT_TOKEN>
```

**Success Response:**

- Status: `200 OK`

```text
Authenticated user: john@gmail.com
```

## 3. Security

- User passwords are encrypted using BCrypt.
- JWT is used for authentication.
- Protected endpoints require a valid JWT token.
- Input validation is applied to registration and login requests.


## 3. Income Management APIs

All income endpoints require JWT authentication.

### 3.1 Add Income

- **Endpoint:** `POST /api/incomes`
- **Authentication:** Required
- **Description:** Adds a new income record.

**Request Body:**

```json
{
  "amount": 15000,
  "source": "Salary",
  "description": "Monthly salary",
  "incomeDate": "2026-12-01",
  "categoryId": 1
}
```

**Success Response:** `201 Created`

### 3.2 Get All Incomes

- **Endpoint:** `GET /api/incomes`
- **Authentication:** Required
- **Description:** Retrieves all income records belonging to the authenticated user.

**Success Response:** `200 OK`

Returns a list of income records.

### 3.3 Get Income By ID

- **Endpoint:** `GET /api/incomes/{id}`
- **Authentication:** Required
- **Description:** Retrieves a specific income record using its ID.

**Example:** `GET /api/incomes/1`

**Success Response:** `200 OK`

### 3.4 Update Income

- **Endpoint:** `PUT /api/incomes/{id}`
- **Authentication:** Required
- **Description:** Updates an existing income record.

**Example:** `PUT /api/incomes/1`

**Request Body:** Same structure as Add Income.

**Success Response:** `200 OK`

### 3.5 Delete Income

- **Endpoint:** `DELETE /api/incomes/{id}`
- **Authentication:** Required
- **Description:** Deletes an income record using its ID.

**Example:** `DELETE /api/incomes/1`

**Success Response:** `204 No Content`

**Security Note:** Users can access and modify only their own income records.


## 4. Expense Management APIs

All expense endpoints require JWT authentication.

### 4.1 Add Expense

- **Endpoint:** `POST /api/expenses`
- **Authentication:** Required
- **Description:** Adds a new expense record.

**Request Body:**

```json
{
  "amount": 500,
  "description": "Lunch",
  "expenseDate": "2026-12-20",
  "categoryId": 1
}
```

**Success Response:** `201 Created`

### 4.2 Get All Expenses

- **Endpoint:** `GET /api/expenses`
- **Authentication:** Required
- **Description:** Retrieves all expense records belonging to the authenticated user.

**Success Response:** `200 OK`

Returns a list of expense records.

### 4.3 Get Expense By ID

- **Endpoint:** `GET /api/expenses/{id}`
- **Authentication:** Required
- **Description:** Retrieves a specific expense using its ID.

**Example:** `GET /api/expenses/1`

**Success Response:** `200 OK`

### 4.4 Update Expense

- **Endpoint:** `PUT /api/expenses/{id}`
- **Authentication:** Required
- **Description:** Updates an existing expense record.

**Example:** `PUT /api/expenses/1`

**Request Body:** Same structure as Add Expense.

**Success Response:** `200 OK`

### 4.5 Delete Expense

- **Endpoint:** `DELETE /api/expenses/{id}`
- **Authentication:** Required
- **Description:** Deletes an expense record using its ID.

**Example:** `DELETE /api/expenses/1`

**Success Response:** `204 No Content`

**Security Note:** Users can access and modify only their own expense records.


## 5. Budget Management APIs

All budget endpoints require JWT authentication.

### 5.1 Add Budget

- **Endpoint:** `POST /api/budgets`
- **Authentication:** Required
- **Description:** Creates a new monthly budget.

**Request Body:**

```json
{
  "amount": 10000,
  "month": "December",
  "year": 2026
}
```

**Success Response:** `201 Created`

### 5.2 Get All Budgets

- **Endpoint:** `GET /api/budgets`
- **Authentication:** Required
- **Description:** Retrieves all budgets belonging to the authenticated user.

**Success Response:** `200 OK`

Returns a list of budget records.

### 5.3 Get Budget By ID

- **Endpoint:** `GET /api/budgets/{id}`
- **Authentication:** Required
- **Description:** Retrieves a specific budget using its ID.

**Example:** `GET /api/budgets/1`

**Success Response:** `200 OK`

### 5.4 Update Budget

- **Endpoint:** `PUT /api/budgets/{id}`
- **Authentication:** Required
- **Description:** Updates an existing budget.

**Example:** `PUT /api/budgets/1`

**Request Body:** Same structure as Add Budget.

**Success Response:** `200 OK`

### 5.5 Delete Budget

- **Endpoint:** `DELETE /api/budgets/{id}`
- **Authentication:** Required
- **Description:** Deletes a budget using its ID.

**Example:** `DELETE /api/budgets/1`

**Success Response:** `204 No Content`

**Security Note:** Users can manage only their own budget records.


## 6. Category Management APIs

All category endpoints require JWT authentication.

### 6.1 Add Category

- **Endpoint:** `POST /api/categories`
- **Authentication:** Required
- **Description:** Creates a new income or expense category.

**Request Body:**

```json
{
  "name": "Food",
  "description": "Food and dining expenses",
  "type": "EXPENSE"
}
```

**Success Response:** `201 Created`

### 6.2 Get All Categories

- **Endpoint:** `GET /api/categories`
- **Authentication:** Required
- **Description:** Retrieves all categories belonging to the authenticated user.

**Success Response:** `200 OK`

Returns a list of category records.

### 6.3 Update Category

- **Endpoint:** `PUT /api/categories/{id}`
- **Authentication:** Required
- **Description:** Updates an existing category.

**Example:** `PUT /api/categories/1`

**Request Body:** Same structure as Add Category.

**Success Response:** `200 OK`

### 6.4 Delete Category

- **Endpoint:** `DELETE /api/categories/{id}`
- **Authentication:** Required
- **Description:** Deletes a category using its ID.

**Example:** `DELETE /api/categories/1`

**Success Response:** `204 No Content`

**Security Note:** Users can manage only their own categories.


## 7. Dashboard API

### 7.1 Get Dashboard Details

- **Endpoint:** `GET /api/dashboard`
- **Method:** GET
- **Authentication:** Required (JWT)
- **Description:** Retrieves financial summary and dashboard information for the authenticated user.

**Success Response:** `200 OK`

Returns a `DashboardResponse` object containing dashboard information.

**Features:**
- Total income
- Total expenses
- Remaining balance
- Budget information
- Financial overview

**Security Note:** Dashboard data is retrieved only for the authenticated user.


## 8. Reports APIs

All report endpoints require JWT authentication.

### 8.1 Monthly Report

- **Endpoint:** `GET /api/reports/monthly`
- **Method:** GET
- **Authentication:** Required
- **Description:** Retrieves the financial report for a selected month and year.

**Query Parameters:**

| Parameter | Description | Validation |
|---|---|---|
| month | Month number | 1–12 |
| year | Report year | 1900–2027 |

**Example:**

```text
GET /api/reports/monthly?month=12&year=2026
```

**Success Response:** `200 OK`

Returns a `MonthlyReportResponse` object.

### 8.2 Category-Wise Report

- **Endpoint:** `GET /api/reports/category-wise`
- **Method:** GET
- **Authentication:** Required
- **Description:** Retrieves expense information grouped by category for a selected month and year.

**Query Parameters:**

- `month`: 1–12
- `year`: 1900–2027

**Example:**

```text
GET /api/reports/category-wise?month=12&year=2026
```

**Success Response:** `200 OK`

Returns a list of `CategoryReportResponse` objects.

### 8.3 Yearly Report

- **Endpoint:** `GET /api/reports/yearly`
- **Method:** GET
- **Authentication:** Required
- **Description:** Retrieves the financial report for a selected year.

**Query Parameter:**

- `year`: 1900–2027

**Example:**

```text
GET /api/reports/yearly?year=2026
```

**Success Response:** `200 OK`

Returns a `YearlyReportResponse` object.

### 8.4 Income and Expense Report

- **Endpoint:** `GET /api/reports/income-expense`
- **Method:** GET
- **Authentication:** Required
- **Description:** Retrieves income, expense and balance information for a selected month and year.

**Query Parameters:**

- `month`: 1–12
- `year`: 1900–2027

**Example:**

```text
GET /api/reports/income-expense?month=12&year=2026
```

**Success Response:** `200 OK`

Returns an `IncomeExpenseReportResponse` object.

### Report Validation

- Month must be between 1 and 12.
- Year must be between 1900 and 2027.
- Invalid parameter values are rejected by validation.


## 9. Backend Test API

### 9.1 Check Backend Status

- **Endpoint:** `GET /api/test`
- **Method:** GET
- **Description:** Checks whether the Smart Expense Tracker backend is running.

**Example:**

```text
GET http://localhost:8080/api/test
```

**Success Response:** `200 OK`

```text
Smart Expense Tracker Backend is Working!
```
