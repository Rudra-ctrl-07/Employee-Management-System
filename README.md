# Employee Management System

A simple Employee Management System built with Java Spring Boot.

## Features

- Create, Read, Update, Delete (CRUD) operations for employees
- RESTful API endpoints
- MySQL database integration
- Validation with Bean Validation (JSR-380)
- Exception handling
- Lombok for reducing boilerplate code
- ModelMapper for DTO mapping

## Project Structure

```
employee-management-system/
└── src/main/java/com/yourname/ems/
    ├── controller/
    │   └── EmployeeController.java
    ├── service/
    │   ├── EmployeeService.java
    │   └── EmployeeServiceImpl.java
    ├── repository/
    │   └── EmployeeRepository.java
    ├── model/
    │   └── Employee.java
    ├── dto/
    │   └── EmployeeDTO.java
    ├── exception/
    │   ├── EmployeeNotFoundException.java
    │   ├── EmployeeAlreadyExistsException.java
    │   ├── ErrorResponse.java
    │   └── GlobalExceptionHandler.java
    └── config/
        └── ModelMapperConfig.java

src/test/java/com/yourname/ems/
└── service/
    └── EmployeeServiceImplTest.java
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

## Setup

1. Clone the repository
2. Create a MySQL database named `employee_management`
3. Update the `src/main/resources/application.properties` file with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/employee_management?useSSL=false&serverTimezone=UTC&createDatabaseIfNotExist=true
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```
4. Build the project:
   ```bash
   mvn clean install
   ```
5. Run the application:
   ```bash
   mvn spring-boot:run
   ```
   or
   ```bash
   java -jar target/employee-management-system-1.0-SNAPSHOT.jar
   ```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/employees` | Create a new employee |
| GET | `/api/employees` | Get all employees |
| GET | `/api/employees/{id}` | Get employee by ID |
| PUT | `/api/employees/{id}` | Update employee by ID |
| DELETE | `/api/employees/{id}` | Delete employee by ID |

## Employee Object

```json
{
  "id": 1,
  "name": "John Doe",
  "department": "Engineering",
  "salary": 75000.00,
  "email": "john.doe@example.com"
}
```

## Example Request

Create an employee:
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "department": "Engineering",
    "salary": 75000.00,
    "email": "john.doe@example.com"
  }'
```

## Error Responses

Validation failures, duplicate emails, missing employees, and unexpected errors all return a consistent JSON shape instead of a raw stack trace:

```json
{
  "timestamp": "2026-07-15T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "fieldErrors": {
    "email": "Email should be valid",
    "salary": "Salary must be positive"
  }
}
```

| Status | Trigger |
|--------|---------|
| 400 Bad Request | `@Valid` failures on the request body |
| 404 Not Found | No employee exists with the given id |
| 409 Conflict | Email is already used by another employee |
| 500 Internal Server Error | Anything unexpected |

## Configuration via Environment Variables

`application.properties` now reads DB credentials from environment variables (falling back to sane local defaults), so you no longer need to hardcode a password in source control:

```bash
export DB_URL="jdbc:mysql://localhost:3306/employee_management?useSSL=false&serverTimezone=UTC&createDatabaseIfNotExist=true"
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

## Running Tests

Unit tests for the service layer (CRUD, not-found, and duplicate-email scenarios) live under `src/test/java`:

```bash
mvn test
```

## Technologies Used

- Spring Boot 3.x
- Java 17
- Spring Data JPA
- MySQL
- Maven
- Lombok
- ModelMapper
- Bean Validation (Jakarta Validation)

## License

This project is licensed under the MIT License.