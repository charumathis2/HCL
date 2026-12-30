package com.hcl.booksapi.controller;

import com.hcl.booksapi.dto.PublisherRequest;
import com.hcl.booksapi.dto.PublisherResponse;
import com.hcl.booksapi.service.PublisherService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/publishers")
@Tag(name = "Publishers Management", description = "APIs for managing publishers")
public class PublisherController {

    private static final String ERROR_SCHEMA = "application/problem+json";
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "email", "city");

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @Operation(summary = "Get paginated publishers",
            description = "Retrieves publishers page by page with validated sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Publishers retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameters",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public ResponseEntity<Page<PublisherResponse>> getPublishers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0 || size < 1 || size > 100
                || !SORTABLE_FIELDS.contains(sortBy)
                || !(direction.equalsIgnoreCase("asc")
                || direction.equalsIgnoreCase("desc"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination or sorting parameters");
        }

        return ResponseEntity.ok(
                publisherService.getPublishers(page, size, sortBy, direction));
    }

    @Operation(summary = "Get publisher by ID",
            description = "Retrieves a publisher using its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Publisher retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Publisher not found",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PublisherResponse> getPublisherById(
            @Parameter(description = "ID of the publisher", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(publisherService.getPublisherById(id));
    }

    @Operation(summary = "Create a publisher",
            description = "Creates a new publisher after validating unique email and field constraints.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Publisher created successfully",
                    content = @Content(schema = @Schema(implementation = PublisherResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Publisher email already exists",
                    content = @Content(mediaType = ERROR_SCHEMA,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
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

    @Operation(summary = "Update a publisher",
            description = "Updates an existing publisher by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Publisher updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Publisher not found"),
            @ApiResponse(responseCode = "409", description = "Publisher email already exists")
    })
    @PutMapping("/{id}")
    public ResponseEntity<PublisherResponse> updatePublisher(
            @Parameter(description = "ID of the publisher", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PublisherRequest request) {

        return ResponseEntity.ok(
                publisherService.updatePublisher(id, request));
    }

    @Operation(summary = "Delete a publisher",
            description = "Deletes a publisher by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Publisher deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Publisher not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePublisher(
            @Parameter(description = "ID of the publisher", example = "1")
            @PathVariable Long id) {
        publisherService.deletePublisher(id);
        return ResponseEntity.noContent().build();
    }
}
