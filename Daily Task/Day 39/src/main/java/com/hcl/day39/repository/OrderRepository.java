package com.hcl.day39.repository;

import com.hcl.day39.model.Order;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final AtomicLong seq = new AtomicLong(2L);
    private final Map<Long, Order> store = new ConcurrentHashMap<>();

    public OrderRepository() {
        store.put(1L, new Order(1L, "alice", "Spring Security Handbook", 1, "CREATED", Instant.now()));
        store.put(2L, new Order(2L, "bob", "Cloud Architecture Guide", 2, "CREATED", Instant.now()));
    }

    public Order save(String owner, String itemName, int quantity) {
        long id = seq.incrementAndGet();
        Order order = new Order(id, owner, itemName, quantity, "CREATED", Instant.now());
        store.put(id, order);
        return order;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Order> findByOwner(String owner) {
        return store.values().stream()
                .filter(order -> order.owner().equals(owner))
                .toList();
    }

    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
