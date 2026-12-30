package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.PublisherResponse;
import com.hcl.booksapi.exception.DuplicateResourceException;
import com.hcl.booksapi.exception.GlobalExceptionHandler;
import com.hcl.booksapi.service.PublisherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PublisherController.class)
@Import(GlobalExceptionHandler.class)
class PublisherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PublisherService publisherService;

    @Test
    void createPublisherReturns201WithLocationHeader() throws Exception {
        PublisherResponse created = new PublisherResponse(
                10L, "O'Reilly Media", "contact@oreilly.com", "Sebastopol");
        when(publisherService.createPublisher(any())).thenReturn(created);

        mockMvc.perform(post("/api/v1/publishers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "O'Reilly Media",
                                  "email": "contact@oreilly.com",
                                  "city": "Sebastopol"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/publishers/10"))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void createPublisherReturns409OnDuplicateEmail() throws Exception {
        when(publisherService.createPublisher(any()))
                .thenThrow(new DuplicateResourceException("Publisher email already exists"));

        mockMvc.perform(post("/api/v1/publishers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "O'Reilly Media",
                                  "email": "contact@oreilly.com",
                                  "city": "Sebastopol"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));
    }

    @Test
    void createPublisherRejectsOversizedName() throws Exception {
        String longName = "A".repeat(101);

        mockMvc.perform(post("/api/v1/publishers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "email": "contact@oreilly.com",
                                  "city": "Sebastopol"
                                }
                                """.formatted(longName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }
}
