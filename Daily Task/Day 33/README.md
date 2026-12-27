# Day 33 – Spring Data JPA Part 2

## Topics Covered
- Entity relationships using `@OneToMany` and `@ManyToOne`
- Owning side and cascade operations
- Lazy fetching
- Pagination using `Pageable` and `Page`
- Sorting using `Sort`
- Fetch joins and N+1 query prevention
- Transaction management using `@Transactional`
- Rollback on transaction failure
- Optimistic locking using `@Version`

## Implementation

### 1. Author–Book Relationship
- One author can have multiple books.
- `Author` uses `@OneToMany`.
- `Book` uses `@ManyToOne`.
- `Book` owns the relationship through `author_id`.

### 2. Pagination and Sorting
Endpoint:

`GET /api/v1/books/page?page=0&size=5&sortBy=title&direction=asc`

Uses Spring Data JPA `Pageable`, `Page`, and `Sort`.

### 3. N+1 Prevention
- `@EntityGraph(attributePaths = "author")` fetches author details with paginated books.
- `JOIN FETCH` loads author details for an individual book.

### 4. Transaction Management
Endpoint:

`POST /api/v1/books/{id}/borrow`

The borrowing operation is transactional. A simulated failure is included to demonstrate rollback.

### 5. Optimistic Locking
The `Book` entity uses `@Version` to detect conflicting concurrent updates.

## Database Migration
Flyway migration `V2__add_borrowed_copies_and_version.sql` adds:
- `borrowed_copies`
- `version`

## Verification
- Maven build: successful.
- Application startup: successful.
- Pagination endpoint: HTTP 200 OK.
- Borrow rollback and optimistic-lock conflict: implementation added; verification pending.
