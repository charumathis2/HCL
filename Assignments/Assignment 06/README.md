# Assignment 6 – Spring Core, Spring Boot, and REST

## Project: Student Management REST API

### 1. Project Overview
This project is a Spring Boot RESTful web service designed to manage student records. It supports creating, retrieving, updating, partially updating, and deleting student information.

### 2. Technologies Used
- Java 21
- Spring Boot 3.5.6
- Spring Web
- Spring Data JPA
- Hibernate
- H2 In-Memory Database
- Bean Validation
- Swagger UI / OpenAPI
- Maven

### 3. Project Architecture

The application follows a layered architecture:

- **Controller:** Handles HTTP requests and sends responses.
- **Service:** Contains business logic and coordinates operations.
- **Repository:** Communicates with the database using Spring Data JPA.
- **Entity:** Represents the Student database table.
- **DTO:** Transfers request and response data.
- **Mapper:** Converts between Entity and DTO objects.
- **Exception:** Contains custom exceptions and centralized error handling.
- **Config:** Contains OpenAPI configuration.

### 4. REST API Endpoints

Base URL: `http://localhost:8081/api/students`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/students` | Retrieve all students |
| GET | `/api/students/{id}` | Retrieve student by ID |
| POST | `/api/students` | Create a student |
| PUT | `/api/students/{id}` | Update complete student details |
| PATCH | `/api/students/{id}` | Partially update student details |
| DELETE | `/api/students/{id}` | Delete a student |

### 5. Validation
Bean Validation annotations are used to validate incoming student data:

- `@NotBlank` – Ensures required text fields are not empty.
- `@Size` – Checks name length.
- `@Email` – Validates email format.
- `@Min` and `@Max` – Restrict student age.
- `@Valid` – Triggers validation in controller methods.

### 6. Exception Handling
Centralized exception handling is implemented using `@ControllerAdvice`.

- `StudentNotFoundException` returns HTTP 404.
- Validation failures return HTTP 400 with field-level messages.
- Other runtime errors return HTTP 400.

### 7. API Documentation
Swagger UI is available at:

`http://localhost:8081/swagger-ui/index.html`

OpenAPI JSON documentation:

`http://localhost:8081/v3/api-docs`

### 8. Database
The project uses an H2 in-memory database.

- Database name: `studentdb`
- Hibernate automatically creates and updates the database schema.
- H2 console: `http://localhost:8081/h2-console`

### 9. Testing Evidence
Screenshots of the following API tests are stored in the `screenshots` folder:

1. Swagger API documentation
2. Create student
3. Retrieve all students
4. Retrieve student by ID
5. Update student
6. Partially update student
7. Delete student
8. Validation error
9. Student not found error

### 10. How to Run

1. Open the project folder in VS Code.
2. Ensure Java 21 or a compatible JDK and Maven are installed.
3. Run:

```bash
mvn clean package
mvn spring-boot:run
```

4. Open Swagger UI in your browser.

### 11. Conclusion
The project demonstrates the development of a layered Spring Boot REST API with database integration, CRUD operations, validation, centralized exception handling, and OpenAPI documentation.