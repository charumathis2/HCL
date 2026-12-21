
package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import com.hcl.booksapi.dto.BookPatchRequest;

@Service
public class BookService {

    private final Map<Long, BookResponse> books = new ConcurrentHashMap<>();
    private final Map<Long, String> authors = new ConcurrentHashMap<>();
    private final Map<String, Long> authorIds = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(0);
    private final AtomicLong authorIdGenerator = new AtomicLong(0);

    public BookService() {
        createBook(new BookRequest(
                "Java Programming", "James Gosling",
                "Programming", 5, "9780134685991"));

        createBook(new BookRequest(
                "Spring Boot in Action", "Craig Walls",
                "Programming", 3, "9781617292545"));

        createBook(new BookRequest(
                "Clean Code", "Robert C. Martin",
                "Software Engineering", 4, "9780132350884"));
    }

    public List<BookResponse> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public BookResponse getBookById(Long id) {
        return books.get(id);
    }

    public BookResponse createBook(BookRequest request) {

        authorIds.computeIfAbsent(request.author(), name -> {
            Long authorId = authorIdGenerator.incrementAndGet();
            authors.put(authorId, name);
            return authorId;
        });

        Long id = idGenerator.incrementAndGet();

        BookResponse book = new BookResponse(
                id,
                request.title(),
                request.author(),
                request.category(),
                request.totalCopies()
        );

        books.put(id, book);
        return book;
    }

    public BookResponse updateBook(Long id, BookRequest request) {

        if (!books.containsKey(id)) {
            return null;
        }

        authorIds.computeIfAbsent(request.author(), name -> {
            Long authorId = authorIdGenerator.incrementAndGet();
            authors.put(authorId, name);
            return authorId;
        });

        BookResponse updatedBook = new BookResponse(
                id,
                request.title(),
                request.author(),
                request.category(),
                request.totalCopies()
        );

        books.put(id, updatedBook);
        return updatedBook;
    }

    
    public BookResponse patchBook(Long id, BookPatchRequest request) {

        BookResponse existing = books.get(id);

        if (existing == null) {
            return null;
        }

        String updatedAuthor = request.author() != null
                ? request.author()
                : existing.author();

        authorIds.computeIfAbsent(updatedAuthor, name -> {
            Long authorId = authorIdGenerator.incrementAndGet();
            authors.put(authorId, name);
            return authorId;
        });

        BookResponse updated = new BookResponse(
                id,
                request.title() != null ? request.title() : existing.title(),
                updatedAuthor,
                request.category() != null ? request.category() : existing.category(),
                request.totalCopies() != null
                        ? request.totalCopies()
                        : existing.totalCopies()
        );

        books.put(id, updated);
        return updated;
    }


    public boolean deleteBook(Long id) {
        return books.remove(id) != null;
    }

    public List<BookResponse> searchBooks(String keyword) {
        return books.values().stream()
                .filter(book ->
                        book.title().toLowerCase().contains(keyword.toLowerCase())
                        || book.author().toLowerCase().contains(keyword.toLowerCase())
                        || book.category().toLowerCase().contains(keyword.toLowerCase())
                )
                .collect(Collectors.toList());
    }

    public String getAuthorName(Long authorId) {
        return authors.get(authorId);
    }

    public List<BookResponse> getBooksByAuthor(Long authorId) {

        String author = authors.get(authorId);

        if (author == null) {
            return new ArrayList<>();
        }

        return books.values().stream()
                .filter(book -> book.author().equalsIgnoreCase(author))
                .collect(Collectors.toList());
    }
}
