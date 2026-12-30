package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.PublisherRequest;
import com.hcl.booksapi.dto.PublisherResponse;
import com.hcl.booksapi.entity.Publisher;
import com.hcl.booksapi.exception.DuplicateResourceException;
import com.hcl.booksapi.exception.ResourceNotFoundException;
import com.hcl.booksapi.repository.PublisherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublisherServiceTest {

    @Mock
    private PublisherRepository publisherRepository;

    @InjectMocks
    private PublisherService publisherService;

    @Test
    void createPublisherThrowsDuplicateResourceExceptionWhenEmailExists() {
        PublisherRequest request = new PublisherRequest(
                "O'Reilly Media", "contact@oreilly.com", "Sebastopol");
        when(publisherRepository.existsByEmailIgnoreCase("contact@oreilly.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> publisherService.createPublisher(request));
    }

    @Test
    void getPublisherByIdThrowsWhenMissing() {
        when(publisherRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> publisherService.getPublisherById(99L));
    }

    @Test
    void updatePublisherUpdatesFieldsWhenUniqueEmail() {
        Publisher existing = new Publisher("Old", "old@example.com", "CityA");
        when(publisherRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(publisherRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", 1L))
                .thenReturn(false);
        when(publisherRepository.save(any(Publisher.class))).thenAnswer(inv -> inv.getArgument(0));

        PublisherResponse response = publisherService.updatePublisher(
                1L, new PublisherRequest("New", "new@example.com", "CityB"));

        assertEquals("New", response.name());
        assertEquals("new@example.com", response.email());
        assertEquals("CityB", response.city());
    }
}
