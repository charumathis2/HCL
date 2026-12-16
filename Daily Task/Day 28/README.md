
# Day 28 - RESTful API Development

## Objective
Develop a RESTful Books API using Spring Boot, implementing CRUD operations, request/response DTOs, path variables, query parameters, and HTTP response status codes.

## Technologies Used
- Java 21
- Spring Boot 3.5.6
- Spring Web
- Maven
- Postman
- In-memory storage (ConcurrentHashMap)

## Project Structure
```text
Day 28/
├── pom.xml
├── README.md
├── postman/
│   └── Books_API.postman_collection.json
└── src/
    └── main/
        └── java/com/hcl/booksapi/
            ├── BooksApiApplication.java
            ├── controller/
            │   └── BookController.java
            ├── service/
            │   └── BookService.java
            └── dto/
                ├── BookRequest.java
                └── BookResponse.java
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/books | Get all books |
| GET | /api/v1/books/{id} | Get book by ID |
| GET | /api/v1/books/search?keyword=Java | Search books |
| POST | /api/v1/books | Create a book |
| PUT | /api/v1/books/{id} | Update a book |
| DELETE | /api/v1/books/{id} | Delete a book |

## HTTP Status Codes
- 200 OK - Successful GET and PUT requests
- 201 Created - Book created successfully
- 204 No Content - Book deleted successfully
- 404 Not Found - Requested book does not exist

## Features
- Implemented REST controllers using Spring Boot annotations.
- Used Java records for request and response DTOs.
- Implemented CRUD operations.
- Used @PathVariable and @RequestParam.
- Used @RequestBody to receive JSON requests.
- Used ResponseEntity to control HTTP responses.
- Returned a Location header after creating a book.
- Stored books in an in-memory ConcurrentHashMap.
- Created a Postman collection for API testing.

## How to Run

1. Open the project folder in the terminal.
2. Run:

```bash
mvn clean package
mvn spring-boot:run
```

3. Access the API at:

```text
http://localhost:8080/api/v1/books
```

## Testing
All six API operations were tested successfully using PowerShell HTTP requests.

## Learning Outcome
Gained practical experience in designing RESTful APIs, handling HTTP methods and status codes, using DTOs, and building CRUD endpoints with Spring Boot.
