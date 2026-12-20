
# Finora – Deployment Guide

## 1. Prerequisites

Install the following software:

- Java 17
- MySQL Server
- Maven
- Git
- IntelliJ IDEA or another Java IDE
- Modern Web Browser

## 2. Database Setup

1. Start MySQL Server.
2. Open MySQL Workbench.
3. Create the project database.

```sql
CREATE DATABASE smart_expense_tracker;
```

4. Configure database credentials in `application.properties`.

## 3. Backend Setup

1. Open the backend project.
2. Check Java and Maven configuration.
3. Run the application using:

```bash
.\mvnw.cmd spring-boot:run
```

4. Backend runs at:

```text
http://localhost:8080
```

## 4. Frontend Setup

1. Open the frontend folder.
2. Open `intex.html` in a browser.
3. Register a new account.
4. Login using registered credentials.
5. Access the dashboard and other features.

## 5. Build Backend JAR

Run:

```bash
.\mvnw.cmd clean package
```

The generated JAR file will be available inside:

```text
backend/target/
```

## 6. Run the JAR File

```bash
java -jar target/your-application.jar
```

Replace `your-application.jar` with the actual generated JAR filename.

## 7. Production Deployment Considerations

- Use environment variables for database credentials and JWT secrets.
- Use HTTPS.
- Configure production database access.
- Never expose sensitive credentials in GitHub.
- Configure frontend API URLs for the deployed backend.
- Use appropriate production logging and monitoring.
