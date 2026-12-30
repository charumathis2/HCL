package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.BookPatchRequest;
import com.hcl.booksapi.dto.BookRequest;
import com.hcl.booksapi.dto.BorrowBookResponse;
import com.hcl.booksapi.entity.Author;
import com.hcl.booksapi.entity.Book;
import com.hcl.booksapi.exception.BusinessConflictException;
import com.hcl.booksapi.exception.DuplicateResourceException;
import com.hcl.booksapi.exception.ResourceNotFoundException;
import com.hcl.booksapi.repository.AuthorRepository;
import com.hcl.booksapi.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void createBookThrowsOnDuplicateIsbn() {
        BookRequest request = new BookRequest(
                "Effective Java", "Joshua Bloch", "Programming", 5, "9780134685991");
        when(bookRepository.existsByIsbn("9780134685991")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> bookService.createBook(request));
    }

    @Test
    void getBookByIdThrowsWhenMissing() {
        when(bookRepository.findByIdWithAuthor(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(99L));
    }

    @Test
    void borrowBookIncrementsBorrowedCopiesWithoutSimulatedFailure() {
        Author author = new Author("Joshua Bloch");
        Book book = new Book("Effective Java", author, "Programming", 5, "9780134685991");
        book.setBorrowedCopies(1);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowBookResponse response = bookService.borrowBook(1L);

        assertEquals(2, response.borrowedCopies());
        assertEquals(5, response.totalCopies());
        assertEquals("Book borrowed successfully", response.message());
    }

    @Test
    void borrowBookThrowsConflictWhenNoCopiesAvailable() {
        Author author = new Author("Joshua Bloch");
        Book book = new Book("Effective Java", author, "Programming", 2, "9780134685991");
        book.setBorrowedCopies(2);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BusinessConflictException.class, () -> bookService.borrowBook(1L));
    }

    @Test
    void patchBookRejectsTotalCopiesBelowBorrowedCopies() {
        Author author = new Author("Joshua Bloch");
        Book book = new Book("Effective Java", author, "Programming", 5, "9780134685991");
        book.setBorrowedCopies(3);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookPatchRequest patch = new BookPatchRequest(null, null, null, 2);
        assertThrows(BusinessConflictException.class, () -> bookService.patchBook(1L, patch));
    }

    @Test
    void getBooksByAuthorReturnsEmptyListWhenAuthorExists() {
        when(authorRepository.existsById(1L)).thenReturn(true);
        when(bookRepository.findByAuthor_Id(1L)).thenReturn(List.of());

        assertTrue(bookService.getBooksByAuthor(1L).isEmpty());
    }

    @Test
    void getBooksByAuthorThrowsWhenAuthorMissing() {
        when(authorRepository.existsById(42L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBooksByAuthor(42L));
    }
}
