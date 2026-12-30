package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.dto.BorrowBookResponse;
import com.hcl.booksapi.service.BookService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Books Management", description = "Secured APIs for managing books and authors")
public class BookController {

    private static final String ERROR_SCHEMA = "application/problem+json";
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "title", "category", "totalCopies");

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "Get all books",
            description = "Retrieves all available books in JSON or XML format (USER or ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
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
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(value = "/books", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @Operation(summary = "Get book by ID",
            description = "Retrieves a specific book using its ID (USER or ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(value = "/books/{id}", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @Operation(summary = "Create a book",
            description = "Creates a new book after validating the request data (ADMIN only).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created successfully",
                    content = @Content(schema = @Schema(implementation = BookResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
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
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdBook.id())
                .toUri();
        return ResponseEntity.created(location).body(createdBook);
    }

    @Operation(summary = "Update a book",
            description = "Replaces all book details for the specified ID (ADMIN only).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "ISBN conflict or copy count below borrowed copies",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/books/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> updateBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }

    @Operation(summary = "Partially update a book",
            description = "Updates only the supplied book fields (ADMIN only).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book partially updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Copy count below borrowed copies",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping(value = "/books/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BookPatchRequest request) {
        return ResponseEntity.ok(bookService.patchBook(id, request));
    }

    @Operation(summary = "Delete a book",
            description = "Deletes a book using its ID (ADMIN only).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search books",
            description = "Searches books by title, author or category using JPQL (USER or ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Search completed successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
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
            description = "Uses a Spring Data JPA derived query to find books by author name (USER or ADMIN).")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/books/search/author")
    public ResponseEntity<List<BookResponse>> searchBooksByAuthorName(
            @RequestParam String name) {
        return ResponseEntity.ok(bookService.searchBooksByAuthorName(name));
    }

    @Operation(summary = "Get books by author",
            description = "Retrieves all books belonging to an author ID (USER or ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Author books retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Author not found")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping(value = "/authors/{id}/books", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE
    })
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(
            @Parameter(description = "ID of the author", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBooksByAuthor(id));
    }

    @Operation(summary = "Get paginated and sorted books",
            description = "Retrieves books page by page with validated sorting (USER or ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books page retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/books/page")
    public ResponseEntity<Page<BookResponse>> getPaginatedBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0 || size < 1 || size > 100
                || !SORTABLE_FIELDS.contains(sortBy)
                || !(direction.equalsIgnoreCase("asc") || direction.equalsIgnoreCase("desc"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid pagination or sorting parameters");
        }

        return ResponseEntity.ok(bookService.getBooks(page, size, sortBy, direction));
    }

    @Operation(summary = "Borrow a book",
            description = "Borrows one copy inside a transaction (USER or ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book borrowed successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "No copies available or concurrent modification")
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/books/{id}/borrow")
    public ResponseEntity<BorrowBookResponse> borrowBook(
            @Parameter(description = "ID of the book", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(bookService.borrowBook(id));
    }
}
