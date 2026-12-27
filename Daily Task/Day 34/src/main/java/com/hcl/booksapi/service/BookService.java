
package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.entity.Author;
import com.hcl.booksapi.entity.Book;
import com.hcl.booksapi.repository.AuthorRepository;
import com.hcl.booksapi.repository.BookRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream().map(this::convertToResponse).toList();
    }

    // Pagination and sorting
    @Transactional(readOnly = true)
    public Page<BookResponse> getBooks(int page, int size,
                                       String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return bookRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    public BookResponse getBookById(Long id) {
        return bookRepository.findByIdWithAuthor(id)
                .map(this::convertToResponse).orElse(null);
    }

    public BookResponse createBook(BookRequest request) {
        Author author = getOrCreateAuthor(request.author());

        Book book = new Book(request.title(), author,
                request.category(), request.totalCopies(), request.isbn());

        return convertToResponse(bookRepository.save(book));
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return null;

        book.setTitle(request.title());
        book.setAuthor(getOrCreateAuthor(request.author()));
        book.setCategory(request.category());
        book.setTotalCopies(request.totalCopies());

        return convertToResponse(bookRepository.save(book));
    }

    public BookResponse patchBook(Long id, BookPatchRequest request) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return null;

        if (request.title() != null) book.setTitle(request.title());
        if (request.author() != null)
            book.setAuthor(getOrCreateAuthor(request.author()));
        if (request.category() != null) book.setCategory(request.category());
        if (request.totalCopies() != null)
            book.setTotalCopies(request.totalCopies());

        return convertToResponse(bookRepository.save(book));
    }

    public boolean deleteBook(Long id) {
        if (!bookRepository.existsById(id)) return false;
        bookRepository.deleteById(id);
        return true;
    }

    public List<BookResponse> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword)
                .stream().map(this::convertToResponse).toList();
    }

    public List<BookResponse> searchBooksByAuthorName(String name) {
        return bookRepository.findByAuthor_NameContainingIgnoreCase(name)
                .stream().map(this::convertToResponse).toList();
    }

    public String getAuthorName(Long authorId) {
        return authorRepository.findById(authorId)
                .map(Author::getName).orElse(null);
    }

    public List<BookResponse> getBooksByAuthor(Long authorId) {
        return bookRepository.findByAuthor_Id(authorId)
                .stream().map(this::convertToResponse).toList();
    }

    // Transactional borrow operation
    public void borrowBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (book.getBorrowedCopies() >= book.getTotalCopies()) {
            throw new RuntimeException("No copies available");
        }

        book.setBorrowedCopies(book.getBorrowedCopies() + 1);
        bookRepository.save(book);

        // Demonstrates rollback when a transaction fails
        if (book.getBorrowedCopies() == 2) {
            throw new RuntimeException("Simulated failure: transaction rolled back");
        }
    }

    private Author getOrCreateAuthor(String name) {
        return authorRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> authorRepository.save(new Author(name)));
    }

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
