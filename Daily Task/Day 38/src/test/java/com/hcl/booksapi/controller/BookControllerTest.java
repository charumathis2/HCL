package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.BookResponse;
import com.hcl.booksapi.dto.BorrowBookResponse;
import com.hcl.booksapi.exception.BusinessConflictException;
import com.hcl.booksapi.exception.GlobalExceptionHandler;
import com.hcl.booksapi.repository.RevokedAccessTokenRepository;
import com.hcl.booksapi.security.CustomAccessDeniedHandler;
import com.hcl.booksapi.security.CustomAuthenticationEntryPoint;
import com.hcl.booksapi.security.JwtAuthenticationFilter;
import com.hcl.booksapi.security.JwtService;
import com.hcl.booksapi.security.SecurityConfig;
import com.hcl.booksapi.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import({
        GlobalExceptionHandler.class,
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        CustomAuthenticationEntryPoint.class,
        CustomAccessDeniedHandler.class
})
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private RevokedAccessTokenRepository revokedAccessTokenRepository;

    @Test
    void unauthenticatedRequestReturnsCustom401Json() throws Exception {
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanReadAndBorrowBooksButCannotCreateOrDelete() throws Exception {
        when(bookService.getAllBooks()).thenReturn(
                List.of(new BookResponse(1L, "Clean Code", "Robert Martin", "Software", 3)));
        when(bookService.borrowBook(1L))
                .thenReturn(new BorrowBookResponse(1L, 1, 3, "Book borrowed successfully"));

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));

        mockMvc.perform(post("/api/v1/books/1/borrow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.borrowedCopies").value(1));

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
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));

        mockMvc.perform(delete("/api/v1/books/1"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateAndDeleteBooks() throws Exception {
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

        mockMvc.perform(delete("/api/v1/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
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
    @WithMockUser(roles = "USER")
    void getPaginatedBooksRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/v1/books/page").param("sortBy", "invalidField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllBooksSupportsXmlContentNegotiation() throws Exception {
        when(bookService.getAllBooks()).thenReturn(
                List.of(new BookResponse(1L, "Clean Code", "Robert Martin", "Software", 3)));

        mockMvc.perform(get("/api/v1/books").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));
    }

    @Test
    @WithMockUser(roles = "USER")
    void borrowBookHandlesConflict() throws Exception {
        when(bookService.borrowBook(2L))
                .thenThrow(new BusinessConflictException("No copies available for borrowing"));

        mockMvc.perform(post("/api/v1/books/2/borrow"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));
    }
}
