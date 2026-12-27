
package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.service.BookService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ExampleObject;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ProblemDetail;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Books Management", description = "APIs for managing books and authors")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    private static final String ERROR_SCHEMA = "application/problem+json";

    @Operation(summary = "Get all books",
            description = "Retrieves all available books in JSON or XML format.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "about:blank",
                                      "title": "Internal Server Error",
                                      "status": 500,
                                      "detail": "An unexpected error occurred"
                                    }
                                    """)))
    })
    @GetMapping(value = "/books", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @Operation(summary = "Get book by ID",
            description = "Retrieves a specific book using its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "about:blank",
                                      "title": "Not Found",
                                      "status": 404,
                                      "detail": "Book not found"
                                    }
                                    """)))
    })
    @GetMapping(value = "/books/{id}", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id) {

        BookResponse book = bookService.getBookById(id);

        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        return ResponseEntity.ok(book);
    }

    @Operation(summary = "Create a book",
            description = "Creates a new book after validating the request data.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created successfully",
                    content = @Content(schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "about:blank",
                                      "title": "Bad Request",
                                      "status": 400,
                                      "detail": "Validation failed"
                                    }
                                    """)))
    })
    @PostMapping(value = "/books", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> createBook(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Book details to create",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BookRequest.class))
            )
            @Valid @RequestBody BookRequest request) {

        BookResponse createdBook = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
    }

    @Operation(summary = "Update a book",
            description = "Replaces all book details for the specified ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "about:blank",
                                      "title": "Not Found",
                                      "status": 404,
                                      "detail": "Book not found"
                                    }
                                    """)))
    })
    @PutMapping(value = "/books/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {

        BookResponse updatedBook = bookService.updateBook(id, request);

        if (updatedBook == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        return ResponseEntity.ok(updatedBook);
    }

    @Operation(summary = "Partially update a book",
            description = "Updates only the supplied book fields.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book partially updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "about:blank",
                                      "title": "Not Found",
                                      "status": 404,
                                      "detail": "Book not found"
                                    }
                                    """)))
    })
    @PatchMapping(value = "/books/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookPatchRequest request) {

        BookResponse updatedBook = bookService.patchBook(id, request);

        if (updatedBook == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        return ResponseEntity.ok(updatedBook);
    }

    @Operation(summary = "Delete a book",
            description = "Deletes a book using its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "type": "about:blank",
                                      "title": "Not Found",
                                      "status": 404,
                                      "detail": "Book not found"
                                    }
                                    """)))
    })
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id) {

        boolean deleted = bookService.deleteBook(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search books",
            description = "Searches books by title, author or category using JPQL.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Search completed successfully")
    })
    @GetMapping(value = "/books/search", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> searchBooks(
            @Parameter(description = "Keyword to search for", example = "Java")
            @RequestParam String keyword) {

        return ResponseEntity.ok(bookService.searchBooks(keyword));
    }

    @Operation(summary = "Search books by author name",
            description = "Uses a Spring Data JPA derived query to find books by author name.")
    @GetMapping("/books/search/author")
    public ResponseEntity<List<BookResponse>> searchBooksByAuthorName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                bookService.searchBooksByAuthorName(name)
        );
    }

    @Operation(summary = "Get books by author",
            description = "Retrieves all books belonging to an author ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Author books retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Author not found or has no books")
    })
    @GetMapping(value = "/authors/{id}/books", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @Parameter(description = "ID of the author", example = "1")
            @PathVariable Long id) {

        List<BookResponse> books = bookService.getBooksByAuthor(id);

        if (books.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Author not found or has no books");
        }

        return ResponseEntity.ok(books);
    }
        @Operation(summary = "Get paginated and sorted books",
            description = "Retrieves books page by page with sorting.")
    @GetMapping("/books/page")
    public ResponseEntity<?> getPaginatedBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }

        return ResponseEntity.ok(
                bookService.getBooks(page, size, sortBy, direction));
    }

    @Operation(summary = "Borrow a book",
            description = "Borrows one copy inside a transaction.")
    @PostMapping("/books/{id}/borrow")
    public ResponseEntity<String> borrowBook(@PathVariable Long id) {
        bookService.borrowBook(id);
        return ResponseEntity.ok("Book borrowed successfully");
    }
}

