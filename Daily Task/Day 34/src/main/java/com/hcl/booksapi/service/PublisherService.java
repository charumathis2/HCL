
package com.hcl.booksapi.service;

import com.hcl.booksapi.dto.PublisherRequest;
import com.hcl.booksapi.dto.PublisherResponse;
import com.hcl.booksapi.entity.Publisher;
import com.hcl.booksapi.exception.ResourceNotFoundException;
import com.hcl.booksapi.repository.PublisherRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PublisherService {

    private final PublisherRepository publisherRepository;

    public PublisherService(PublisherRepository publisherRepository) {
        this.publisherRepository = publisherRepository;
    }

    @Transactional(readOnly = true)
    public Page<PublisherResponse> getPublishers(
            int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return publisherRepository
                .findAll(PageRequest.of(page, size, sort))
                .map(this::convertToResponse);
    }

    @Transactional(readOnly = true)
    public PublisherResponse getPublisherById(Long id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Publisher not found"));

        return convertToResponse(publisher);
    }

    public PublisherResponse createPublisher(PublisherRequest request) {

        if (publisherRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Publisher email already exists");
        }

        Publisher publisher = new Publisher(
                request.name(), request.email(), request.city());

        return convertToResponse(publisherRepository.save(publisher));
    }

    public PublisherResponse updatePublisher(
            Long id, PublisherRequest request) {

        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Publisher not found"));

        if (publisherRepository.existsByEmailIgnoreCaseAndIdNot(
                request.email(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Publisher email already exists");
        }

        publisher.setName(request.name());
        publisher.setEmail(request.email());
        publisher.setCity(request.city());

        return convertToResponse(publisherRepository.save(publisher));
    }

    public void deletePublisher(Long id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Publisher not found"));

        publisherRepository.delete(publisher);
    }

    private PublisherResponse convertToResponse(Publisher publisher) {
        return new PublisherResponse(
                publisher.getId(),
                publisher.getName(),
                publisher.getEmail(),
                publisher.getCity()
        );
    }
}
