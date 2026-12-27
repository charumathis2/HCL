
# Day 32 – Spring Data JPA Part 1

## Objective
Integrate Spring Data JPA with MySQL and implement database persistence using repositories and Flyway migrations.

## Technologies
- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- Hibernate
- MySQL
- Flyway
- Maven

## Implementation
- Created Book and Author JPA entities.
- Established a Many-to-One relationship between Book and Author.
- Implemented BookRepository and AuthorRepository.
- Used JpaRepository for database CRUD operations.
- Implemented derived query methods.
- Implemented custom JPQL search using @Query.
- Replaced in-memory storage with MySQL persistence.
- Used constructor dependency injection.
- Created database tables through Flyway migration.

## Database Tables
- authors
- books
- flyway_schema_history

## API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/books | Get all books |
| GET | /api/v1/books/{id} | Get book by ID |
| POST | /api/v1/books | Create a book |
| PUT | /api/v1/books/{id} | Update a book |
| PATCH | /api/v1/books/{id} | Partially update a book |
| DELETE | /api/v1/books/{id} | Delete a book |
| GET | /api/v1/books/search?keyword=Java | JPQL search |
| GET | /api/v1/books/search/author?name=Joshua | Derived query |
| GET | /api/v1/authors/{id}/books | Get books by author |

## Flyway Migration
Migration file:
`src/main/resources/db/migration/V1__create_authors_and_books_tables.sql`

## Verification
- Maven clean compile successful.
- Flyway migration successful.
- MySQL tables created successfully.
- Book creation tested through Postman.
- GET all books tested.
- Persistence verified after application restart.
- JPQL search tested.
- Derived query tested.
