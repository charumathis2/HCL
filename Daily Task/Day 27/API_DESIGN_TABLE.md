# Day 27 – REST API Design Table
## Project: School Library Management System

Base URL: `/api/v1`

| Resource | Method | Endpoint | Request | Response | Status Codes |
|---|---|---|---|---|---|
| Books | GET | `/books` | None | List of books | 200, 500 |
| Book | GET | `/books/{id}` | Book ID | Book details | 200, 404, 500 |
| Books | POST | `/books` | Book JSON | Created book | 201, 400, 409, 500 |
| Book | PUT | `/books/{id}` | Complete book JSON | Updated book | 200, 400, 404, 409, 500 |
| Book | PATCH | `/books/{id}` | Fields to update | Updated book | 200, 400, 404, 422, 500 |
| Book | DELETE | `/books/{id}` | Book ID | No response body | 204, 404, 500 |
| Students | GET | `/students` | None | List of students | 200, 500 |
| Student | GET | `/students/{id}` | Student ID | Student details | 200, 404, 500 |
| Students | POST | `/students` | Student JSON | Created student | 201, 400, 409, 500 |
| Student | PUT | `/students/{id}` | Complete student JSON | Updated student | 200, 400, 404, 500 |
| Student | PATCH | `/students/{id}` | Fields to update | Updated student | 200, 400, 404, 422, 500 |
| Student | DELETE | `/students/{id}` | Student ID | No response body | 204, 404, 500 |
| Borrow Records | GET | `/borrow-records` | None | List of borrow records | 200, 500 |
| Borrow Record | GET | `/borrow-records/{id}` | Record ID | Borrow details | 200, 404, 500 |
| Borrow Records | POST | `/borrow-records` | Student ID and Book ID | Created borrow record | 201, 400, 404, 409, 500 |
| Borrow Record | PATCH | `/borrow-records/{id}` | Return details | Updated borrow record | 200, 400, 404, 409, 500 |
| Borrow Record | DELETE | `/borrow-records/{id}` | Record ID | No response body | 204, 404, 500 |
| Categories | GET | `/categories` | None | List of categories | 200, 500 |
| Category | GET | `/categories/{id}` | Category ID | Category details | 200, 404, 500 |
| Categories | POST | `/categories` | Category JSON | Created category | 201, 400, 409, 500 |
| Category | DELETE | `/categories/{id}` | Category ID | No response body | 204, 404, 409, 500 |

## Standard Request Examples

### Create Book – POST /api/v1/books

```json
{
  "title": "Java Programming",
  "author": "James Gosling",
  "isbn": "9781234567890",
  "categoryId": 1,
  "availableCopies": 5
}
```

### Successful Response – 201 Created

```json
{
  "id": 101,
  "title": "Java Programming",
  "author": "James Gosling",
  "isbn": "9781234567890",
  "categoryId": 1,
  "availableCopies": 5
}
```

### Error Response – 404 Not Found

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Book not found",
  "path": "/api/v1/books/101"
}
```

## REST Design Rules

1. Use resource-based URLs with plural nouns.
2. Use HTTP methods to represent operations.
3. Use lowercase letters in URLs.
4. Use hyphens for multiword resource names.
5. Use `/api/v1` for API versioning.
6. Use nested URLs only for meaningful relationships.
7. GET must not modify server data.
8. POST creates a new resource.
9. PUT replaces a complete resource.
10. PATCH updates selected fields.
11. DELETE removes a resource.
12. Use appropriate HTTP status codes.
13. Keep APIs stateless.
14. Use JSON for request and response bodies.
15. Use authentication and authorization for protected endpoints.

## HTTP Status Codes

| Code | Meaning | Usage |
|---|---|---|
| 200 | OK | Successful request |
| 201 | Created | Resource created |
| 204 | No Content | Successful deletion |
| 400 | Bad Request | Invalid request |
| 401 | Unauthorized | Authentication required |
| 403 | Forbidden | Insufficient permission |
| 404 | Not Found | Resource does not exist |
| 409 | Conflict | Duplicate or conflicting data |
| 422 | Unprocessable Entity | Validation failure |
| 500 | Internal Server Error | Unexpected server error |

## Idempotency and Safety

| Method | Safe? | Idempotent? |
|---|---|---|
| GET | Yes | Yes |
| POST | No | No (generally) |
| PUT | No | Yes |
| PATCH | No | Not necessarily |
| DELETE | No | Yes |

- Safe methods do not modify server state.
- Idempotent methods produce the same intended server state when repeated.
- DELETE may return different response codes on repeated requests, but the intended final state remains the same.

## Statelessness

Each API request must contain all information needed to process it. The server should not depend on previous requests to understand the current request.

## HATEOAS Awareness

HATEOAS allows API responses to include links to related actions or resources.

Example:

```json
{
  "id": 101,
  "title": "Java Programming",
  "links": {
    "self": "/api/v1/books/101",
    "borrow": "/api/v1/borrow-records"
  }
}
```