
# Finora – System Architecture

## 1. Architecture Overview

Finora follows a layered architecture using Spring Boot.
The frontend communicates with the backend through REST APIs.
JWT authentication protects secured endpoints.

## 2. System Architecture Diagram

```mermaid
flowchart TD
    A[User] --> B[Frontend - HTML, CSS, JavaScript]
    B -->|HTTP Requests / Fetch API| C[Spring Boot REST API]
    C --> D[JWT Authentication Filter]
    D --> E[Security Configuration]
    E --> F[Controller Layer]
    F --> G[Service Layer]
    G --> H[Repository Layer]
    H --> I[(MySQL Database)]

    F --> J[DTO Layer]
    J --> B

    G --> K[Business Logic]
    K --> H
```

## 3. Backend Layers

### Controller Layer
Handles HTTP requests and returns API responses.

### Service Layer
Contains business logic and application operations.

### Repository Layer
Communicates with the MySQL database using Spring Data JPA.

### Model Layer
Defines database entities such as User, Income, Expense, Budget and Category.

### DTO Layer
Transfers request and response data between frontend and backend.

### Security Layer
Handles JWT authentication, authorization and password security.

## 4. Technology Stack

- Frontend: HTML, CSS, JavaScript
- Backend: Java 17, Spring Boot
- Security: Spring Security, JWT, BCrypt
- Database: MySQL
- ORM: Spring Data JPA
- Build Tool: Maven
