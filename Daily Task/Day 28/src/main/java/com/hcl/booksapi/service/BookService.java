package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final Map<Long, BookResponse> books = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public BookService() {
        createBook(new BookRequest("Java Programming", "James Gosling", "Programming", 5));
        createBook(new BookRequest("Spring Boot in Action", "Craig Walls", "Programming", 3));
        createBook(new BookRequest("Clean Code", "Robert C. Martin", "Software Engineering", 4));
    }

    public List<BookResponse> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public BookResponse getBookById(Long id) {
        return books.get(id);
    }

    public BookResponse createBook(BookRequest request){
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
}