package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.dto.BorrowBookResponse;
import com.hcl.booksapi.entity.Author;
import com.hcl.booksapi.entity.Book;
import com.hcl.booksapi.exception.BusinessConflictException;
import com.hcl.booksapi.exception.DuplicateResourceException;
import com.hcl.booksapi.exception.ResourceNotFoundException;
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

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream().map(this::convertToResponse).toList();
    }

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

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        return bookRepository.findByIdWithAuthor(id)
                .map(this::convertToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }

    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("Book with this ISBN already exists");
        }

        Author author = getOrCreateAuthor(request.author());

        Book book = new Book(request.title(), author,
                request.category(), request.totalCopies(), request.isbn());

        return convertToResponse(bookRepository.save(book));
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new DuplicateResourceException("Book with this ISBN already exists");
        }

        if (request.totalCopies() < book.getBorrowedCopies()) {
            throw new BusinessConflictException(
                    "Total copies cannot be less than borrowed copies (" + book.getBorrowedCopies() + ")");
        }

        book.setTitle(request.title());
        book.setAuthor(getOrCreateAuthor(request.author()));
        book.setCategory(request.category());
        book.setTotalCopies(request.totalCopies());
        book.setIsbn(request.isbn());

        return convertToResponse(bookRepository.save(book));
    }

    public BookResponse patchBook(Long id, BookPatchRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (request.totalCopies() != null && request.totalCopies() < book.getBorrowedCopies()) {
            throw new BusinessConflictException(
                    "Total copies cannot be less than borrowed copies (" + book.getBorrowedCopies() + ")");
        }

        if (request.title() != null) book.setTitle(request.title());
        if (request.author() != null)
            book.setAuthor(getOrCreateAuthor(request.author()));
        if (request.category() != null) book.setCategory(request.category());
        if (request.totalCopies() != null)
            book.setTotalCopies(request.totalCopies());

        return convertToResponse(bookRepository.save(book));
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        bookRepository.delete(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword)
                .stream().map(this::convertToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> searchBooksByAuthorName(String name) {
        return bookRepository.findByAuthor_NameContainingIgnoreCase(name)
                .stream().map(this::convertToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthor(Long authorId) {
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found");
        }
        return bookRepository.findByAuthor_Id(authorId)
                .stream().map(this::convertToResponse).toList();
    }

    public BorrowBookResponse borrowBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (book.getBorrowedCopies() >= book.getTotalCopies()) {
            throw new BusinessConflictException("No copies available for borrowing");
        }

        book.setBorrowedCopies(book.getBorrowedCopies() + 1);
        Book saved = bookRepository.save(book);

        return new BorrowBookResponse(
                saved.getId(),
                saved.getBorrowedCopies(),
                saved.getTotalCopies(),
                "Book borrowed successfully"
        );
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
