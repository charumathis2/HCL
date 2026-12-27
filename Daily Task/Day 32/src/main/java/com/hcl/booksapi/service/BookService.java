
package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.entity.Author;
import com.hcl.booksapi.entity.Book;
import com.hcl.booksapi.repository.AuthorRepository;
import com.hcl.booksapi.repository.BookRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(
            BookRepository bookRepository,
            AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    // Get all books
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get a book by ID
    public BookResponse getBookById(Long id) {
        return bookRepository.findById(id)
                .map(this::convertToResponse)
                .orElse(null);
    }

    // Create a new book
    public BookResponse createBook(BookRequest request) {

        Author author = getOrCreateAuthor(request.author());

        Book book = new Book(
                request.title(),
                author,
                request.category(),
                request.totalCopies(),
                request.isbn()
        );

        Book savedBook = bookRepository.save(book);

        return convertToResponse(savedBook);
    }

    // Update an existing book
    public BookResponse updateBook(Long id, BookRequest request) {

        Book book = bookRepository.findById(id).orElse(null);

        if (book == null) {
            return null;
        }

        Author author = getOrCreateAuthor(request.author());

        book.setTitle(request.title());
        book.setAuthor(author);
        book.setCategory(request.category());
        book.setTotalCopies(request.totalCopies());
        book.setIsbn(request.isbn());

        return convertToResponse(bookRepository.save(book));
    }

    // Partially update a book
    public BookResponse patchBook(Long id, BookPatchRequest request) {

        Book book = bookRepository.findById(id).orElse(null);

        if (book == null) {
            return null;
        }

        if (request.title() != null) {
            book.setTitle(request.title());
        }

        if (request.author() != null) {
            book.setAuthor(getOrCreateAuthor(request.author()));
        }

        if (request.category() != null) {
            book.setCategory(request.category());
        }

        if (request.totalCopies() != null) {
            book.setTotalCopies(request.totalCopies());
        }

        return convertToResponse(bookRepository.save(book));
    }

    // Delete a book
    public boolean deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }

        bookRepository.deleteById(id);
        return true;
    }

    // Search books using custom JPQL query
    public List<BookResponse> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Search books by author name using a derived query
    public List<BookResponse> searchBooksByAuthorName(String name) {
        return bookRepository.findByAuthor_NameContainingIgnoreCase(name)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    // Get author name using author ID
    public String getAuthorName(Long authorId) {
        return authorRepository.findById(authorId)
                .map(Author::getName)
                .orElse(null);
    }

    // Get all books written by an author
    public List<BookResponse> getBooksByAuthor(Long authorId) {
        return bookRepository.findByAuthor_Id(authorId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Find an existing author or create a new one
    private Author getOrCreateAuthor(String name) {
        return authorRepository.findByNameIgnoreCase(name)
                .orElseGet(() ->
                        authorRepository.save(new Author(name))
                );
    }

    // Convert Book entity into BookResponse DTO
    private BookResponse convertToResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor().getName(),
                book.getCategory(),
                book.getTotalCopies()
        );
    }
}
