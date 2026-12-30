package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.dto.BorrowBookResponse;
import com.hcl.booksapi.exception.BusinessConflictException;
import com.hcl.booksapi.exception.GlobalExceptionHandler;
import com.hcl.booksapi.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void createBookReturns201WithLocationHeader() throws Exception {
        BookResponse created = new BookResponse(1L, "Effective Java", "Joshua Bloch", "Programming", 5);
        when(bookService.createBook(any())).thenReturn(created);

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Effective Java",
                                  "author": "Joshua Bloch",
                                  "category": "Programming",
                                  "totalCopies": 5,
                                  "isbn": "9780134685991"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/books/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createBookRejectsMissingTotalCopiesWith400() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Effective Java",
                                  "author": "Joshua Bloch",
                                  "category": "Programming",
                                  "isbn": "9780134685991"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void getPaginatedBooksRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/v1/books/page").param("sortBy", "invalidField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    void getAllBooksSupportsXmlContentNegotiation() throws Exception {
        when(bookService.getAllBooks()).thenReturn(
                List.of(new BookResponse(1L, "Clean Code", "Robert Martin", "Software", 3)));

        mockMvc.perform(get("/api/v1/books").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test
    void borrowBookReturnsJsonDtoAndHandlesConflict() throws Exception {
        when(bookService.borrowBook(1L))
                .thenReturn(new BorrowBookResponse(1L, 2, 5, "Book borrowed successfully"));

        mockMvc.perform(post("/api/v1/books/1/borrow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.borrowedCopies").value(2));

        when(bookService.borrowBook(2L))
                .thenThrow(new BusinessConflictException("No copies available for borrowing"));

        mockMvc.perform(post("/api/v1/books/2/borrow"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));
    }
}
