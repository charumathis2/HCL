# Day 27 – REST API Design Review
## Project: School Library Management System

### 10 Badly Designed Endpoints and Their Corrections

| No. | Bad Endpoint | Correct Endpoint | Reason |
|---|---|---|---|
| 1 | GET `/deleteBook?id=5` | DELETE `/api/v1/books/5` | Use DELETE for deletion |
| 2 | GET `/getAllBooks` | GET `/api/v1/books` | Use resource-based naming |
| 3 | POST `/createStudent` | POST `/api/v1/students` | Use POST with plural resource |
| 4 | GET `/updateBook/5` | PUT `/api/v1/books/5` | Use PUT for complete updates |
| 5 | POST `/removeStudent/10` | DELETE `/api/v1/students/10` | Use DELETE for removal |
| 6 | GET `/book/5/borrow` | POST `/api/v1/borrow-records` | Use a resource for borrow records |
| 7 | POST `/api/v1/getStudentDetails` | GET `/api/v1/students/{id}` | Use GET to retrieve information |
| 8 | GET `/api/v1/books?delete=true` | DELETE `/api/v1/books/{id}` | GET must not modify data |
| 9 | POST `/api/v1/updateBookAvailability/5` | PATCH `/api/v1/books/5` | Use PATCH for partial updates |
| 10 | GET `/api/v1/all_students` | GET `/api/v1/students` | Use plural nouns and hyphen-based naming |

### API Design Principles Followed

1. Resource-based URL naming.
2. Correct HTTP methods.
3. Appropriate status codes.
4. Consistent URL structure.
5. API versioning using `/api/v1`.
6. Safe and idempotent methods.
7. Stateless communication.
8. Proper request and response formats.
9. Meaningful resource relationships.
10. Consistent error handling.

### Conclusion

The School Library Management System API follows REST design principles by using resource-oriented URLs, appropriate HTTP methods, standard status codes, stateless communication, and consistent naming conventions. These practices improve API readability, maintainability, and scalability.