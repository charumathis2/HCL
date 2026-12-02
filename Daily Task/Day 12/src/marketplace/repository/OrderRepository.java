
package marketplace.repository;

import marketplace.model.Order;
import java.util.*;

public class OrderRepository {
    private final Map<Integer, Order> orders = new HashMap<>();

    public void save(Order order) {
        orders.put(order.getId(), order);
    }

    public Optional<Order> findById(int id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> findByBuyerId(int buyerId) {
        return orders.values().stream()
                .filter(order -> order.getBuyerId() == buyerId)
                .toList();
    }
}
