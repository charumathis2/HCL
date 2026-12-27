
package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.PublisherRequest;
import com.hcl.booksapi.dto.PublisherResponse;
import com.hcl.booksapi.service.PublisherService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/publishers")
public class PublisherController {

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @GetMapping
    public ResponseEntity<Page<PublisherResponse>> getPublishers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0 || size < 1 || size > 100
                || !isSortableField(sortBy)
                || !(direction.equalsIgnoreCase("asc")
                || direction.equalsIgnoreCase("desc"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination or sorting parameters");
        }

        return ResponseEntity.ok(
                publisherService.getPublishers(page, size, sortBy, direction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublisherResponse> getPublisherById(
            @PathVariable Long id) {
        return ResponseEntity.ok(publisherService.getPublisherById(id));
    }

    @PostMapping
    public ResponseEntity<PublisherResponse> createPublisher(
            @Valid @RequestBody PublisherRequest request) {

        PublisherResponse createdPublisher =
                publisherService.createPublisher(request);

        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdPublisher.id())
                        .toUri())
                .body(createdPublisher);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PublisherResponse> updatePublisher(
            @PathVariable Long id,
            @Valid @RequestBody PublisherRequest request) {

        return ResponseEntity.ok(
                publisherService.updatePublisher(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublisher(@PathVariable Long id) {
        publisherService.deletePublisher(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isSortableField(String sortBy) {
        return sortBy.equals("id")
                || sortBy.equals("name")
                || sortBy.equals("email")
                || sortBy.equals("city");
    }
}
