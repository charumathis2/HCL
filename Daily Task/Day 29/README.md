
# Day 29 - RESTful API Development Part 2

## Technologies
- Java 21
- Spring Boot 3.5.6
- Maven
- Jackson XML
- Postman

## Features
1. JSON and XML content negotiation.
2. Accept header support.
3. Request mapping using produces and consumes.
4. PATCH for partial updates.
5. Nested author-books resources.
6. URI-based API versioning.
7. Complete CRUD and search operations.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/books | Get all books |
| GET | /api/v1/books/{id} | Get book by ID |
| POST | /api/v1/books | Create book |
| PUT | /api/v1/books/{id} | Replace book |
| PATCH | /api/v1/books/{id} | Partially update book |
| DELETE | /api/v1/books/{id} | Delete book |
| GET | /api/v1/books/search?keyword=Java | Search books |
| GET | /api/v1/authors/{id}/books | Get author's books |

## Content Negotiation

Use the Accept header to select response format:

- application/json
- application/xml

POST, PUT and PATCH accept JSON request bodies.

## PATCH Example

PATCH /api/v1/books/1

{
  "totalCopies": 10
}

Only the supplied field is modified.

## Nested Resource

GET /api/v1/authors/1/books

Returns all books belonging to the author with ID 1.

## API Versioning

This project uses URI versioning:

/api/v1/books

Other approaches include:
- Query parameter versioning
- Custom request header versioning
- Media type versioning

## Run Application

mvn clean spring-boot:run
