package com.hcl.day39.controller;

import com.hcl.day39.dto.CreateOrderRequest;
import com.hcl.day39.dto.OrderResponse;
import com.hcl.day39.model.Order;
import com.hcl.day39.repository.OrderRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Remediated Order controller fixing Config 3 flaws:
 * - F3-1: Enforces ownership check on GET /api/orders/{id} (owner or ADMIN).
 * - F3-2: Enforces ownership check on DELETE /api/orders/{id} (owner or ADMIN).
 * - F3-3: Restricts GET /api/orders (all users' orders) to ROLE_ADMIN via @PreAuthorize.
 * - F3-4: Uses strict CreateOrderRequest DTO; owner & status are server-assigned only.
 * - F3-5: Logs only orderId and actor username — NEVER tokens or full raw bodies.
 * - F3-6: GlobalExceptionHandler returns generic safe JSON errors without stack traces.
 */
@RestController
@RequestMapping("/api/orders")
public class HardenedOrderController {

    private static final Logger log = LoggerFactory.getLogger(HardenedOrderController.class);

    private final OrderRepository orderRepository;

    public HardenedOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> listAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/my")
    public List<OrderResponse> listMyOrders(Authentication authentication) {
        return orderRepository.findByOwner(authentication.getName()).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id, Authentication authentication) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        assertOwnerOrAdmin(order, authentication);
        return ResponseEntity.ok(toResponse(order));
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication
    ) {
        String actor = authentication.getName();
        Order saved = orderRepository.save(actor, request.itemName(), request.quantity());
        log.info("Order created orderId={} actor={}", saved.id(), actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id, Authentication authentication) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        assertOwnerOrAdmin(order, authentication);
        orderRepository.deleteById(id);
        log.info("Order deleted orderId={} actor={}", id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    private void assertOwnerOrAdmin(Order order, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean isOwner = order.owner().equals(authentication.getName());
        if (!isOwner && !isAdmin) {
            log.warn("Forbidden order access orderId={} actor={}", order.id(), authentication.getName());
            throw new AccessDeniedException("You do not have permission to access this order");
        }
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.id(),
                order.owner(),
                order.itemName(),
                order.quantity(),
                order.status(),
                order.createdAt()
        );
    }
}
