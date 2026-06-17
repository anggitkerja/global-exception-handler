# Global Exception Handler & API Logging (Production Grade)

A great global error handling strategy operates like an impenetrable filter jacket around your application. No matter where an error happens (Controller, Service, or Database), it gets caught, processed, secured, and transformed into a standardized API response before reaching the client.

This Spring Boot project serves as a **Production-Grade Boilerplate** demonstrating how to properly handle exceptions, wrap API responses consistently, and implement robust request/response logging using standard Servlet Filters.

## ✨ Key Features

### 1. Centralized Global Exception Handling (`@ControllerAdvice`)
Catches and translates all exceptions into a clean JSON response instead of showing the default Tomcat HTML Whitelabel Error Page. It safely handles:
- **Business Exceptions:** Custom exceptions like `GeneralException` and `NotFoundException`.
- **Validation Errors:** Extracts and formats `@Valid` constraint violations (`MethodArgumentNotValidException`) into a readable Key-Value map.
- **Routing & Method Errors:** Handles invalid API URLs (`NoHandlerFoundException` - 404) and invalid HTTP Methods (`HttpRequestMethodNotSupportedException` - 405).

### 2. Secure by Design (No Information Leakage)
Database query errors (`DataAccessException`) and unpredictable 500 errors (`Exception`) are caught, their actual messages hidden from the client, and replaced with safe, generic messages. The actual stack traces are explicitly logged to the server console for developers to debug safely.

### 3. Traceability (Trace ID Correlation)
Uses a `TraceIdFilter` alongside `MDC (Mapped Diagnostic Context)` to generate and attach a unique `traceId` to every incoming request. This ID is attached to:
- Every line of the application log on the console.
- The final JSON payload returned to the client (`trace_id`).

### 4. Full API Request & Response Logging
Uses `ApiLoggingFilter` paired with Spring's `ContentCachingRequestWrapper` and `ContentCachingResponseWrapper` to intercept HTTP streams. It automatically logs:
- Incoming API Requests (Method & URI) *before* processing.
- Outgoing API Responses (Status Code, Execution Time, Request Payload, and Response Payload) *after* processing, **even if an exception was thrown and caught**.

### 5. Automatic Response Wrapper (`ResponseBodyAdvice`)
The `GlobalResponseWrapper` ensures that controllers can simply return raw Objects or Strings, and the system will automatically wrap them inside the standard `ApiResponse` format.

---

## 🚀 Getting Started

Follow these step-by-step instructions to get the application running on your local machine.

### Prerequisites
Before you begin, ensure you have the following installed:
- **Java Development Kit (JDK) 25** or higher.
- **Maven** (optional, as the project includes the Maven Wrapper `mvnw`).
- **Microsoft SQL Server** (or you can change the DB properties in `application.properties` to PostgreSQL/MySQL).

### Step 1: Database Configuration
1. Open SQL Server Management Studio (SSMS) or Azure Data Studio.
2. Create a new database named `clean_architecture`:
   ```sql
   CREATE DATABASE clean_architecture;
   ```
3. Open `src/main/resources/application.properties` and verify your connection credentials:
   ```properties
   spring.datasource.url=jdbc:sqlserver://127.0.0.1:1433;database=clean_architecture;encrypt=false;
   spring.datasource.username=sa
   spring.datasource.password=Allrole123!
   ```
   *(Change the username and password to match your local SQL Server instance)*.

### Step 2: Build the Project
Open a terminal in the root directory of the project and run the Maven wrapper to clean and compile the project, ensuring all dependencies are downloaded:
**Windows:**
```cmd
.\mvnw.cmd clean install -DskipTests
```
**Mac/Linux:**
```bash
./mvnw clean install -DskipTests
```

### Step 3: Run the Application
Start the Spring Boot server using the following command:
**Windows:**
```cmd
.\mvnw.cmd spring-boot:run
```
**Mac/Linux:**
```bash
./mvnw spring-boot:run
```
The server will start on port `8005` (as defined in `application.properties`). Hibernate will automatically create the `users` table for you based on the `@Entity` model and the `schema.sql`.

---

## 🧪 Testing the Features

You can use Postman, Insomnia, or cURL to test the endpoints and observe the logging/exception handling behavior.

### 1. Success Scenario (Auto-Wrapping)
**Request:**
```bash
curl -X POST http://localhost:8005/api/users \
     -H "Content-Type: application/json" \
     -d "{\"name\": \"John Doe\", \"email\": \"john@example.com\"}"
```
**Response:** *(Automatically wrapped in ApiResponse)*
```json
{
  "status": "success",
  "message": "Operation completed successfully",
  "trace_id": "c92842...",
  "data": {
    "id": "abc-123",
    "name": "John Doe",
    "email": "john@example.com"
  }
}
```

### 2. Handled Not Found Error (404)
**Request:**
```bash
curl -X GET http://localhost:8005/api/users/invalid-id
```
**Response:**
```json
{
  "status": "failed",
  "message": "User not found with id: invalid-id",
  "trace_id": "a45b91...",
  "data": null
}
```

### 3. Invalid URL Handling (404 NoHandlerFound)
**Request:**
```bash
curl -X GET http://localhost:8005/api/this-endpoint-does-not-exist
```
**Response:** *(No Tomcat HTML error page!)*
```json
{
  "status": "failed",
  "message": "Endpoint not found: /api/this-endpoint-does-not-exist",
  "trace_id": "d76c32...",
  "data": null
}
```

### Check Your Server Console!
For every request above, look at your terminal/console. You will see neatly formatted logs containing the HTTP Method, URI, Request Payload, Response Payload, Status Code, and Execution Time—all linked together perfectly by the `[traceId]`!
