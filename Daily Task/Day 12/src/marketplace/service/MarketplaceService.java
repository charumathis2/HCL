
package marketplace.service;

import marketplace.model.*;
import marketplace.repository.*;
import marketplace.exception.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class MarketplaceService {

    private final FarmerRepository farmerRepository = new FarmerRepository();
    private final CropRepository cropRepository = new CropRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private final Map<Integer, Buyer> buyers = new HashMap<>();

    private final AtomicInteger farmerId = new AtomicInteger(1);
    private final AtomicInteger buyerId = new AtomicInteger(1);
    private final AtomicInteger cropId = new AtomicInteger(101);
    private final AtomicInteger orderId = new AtomicInteger(1);

    // Register farmer
    public Farmer registerFarmer(String name, String phone, String location) {
        Farmer farmer = new Farmer(farmerId.getAndIncrement(), name, phone, location);
        farmerRepository.save(farmer);
        return farmer;
    }

    // Register buyer
    public Buyer registerBuyer(String name, String phone, String location) {
        Buyer buyer = new Buyer(buyerId.getAndIncrement(), name, phone, location);
        buyers.put(buyer.getId(), buyer);
        return buyer;
    }

    // Add crop
    public Crop addCrop(int farmerId, String name, String category,
                        double quantity, double price) {

        farmerRepository.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found"));

        Crop crop = new Crop(cropId.getAndIncrement(), farmerId,
                name, category, quantity, price);

        cropRepository.save(crop);
        return crop;
    }

    // View all available crops
    public List<Crop> getAvailableCrops() {
        return cropRepository.findAll().stream()
                .filter(crop -> crop.getQuantity() > 0)
                .toList();
    }

    // Search crops by name or category
    public List<Crop> searchCrops(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword cannot be empty");
        }

        String search = keyword.toLowerCase();

        return getAvailableCrops().stream()
                .filter(crop -> crop.getName().toLowerCase().contains(search)
                        || crop.getCategory().toLowerCase().contains(search))
                .toList();
    }

    // Update crop quantity and price
    public void updateCrop(int cropId, double quantity, double price) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new CropNotFoundException("Crop not found"));

        crop.setQuantity(quantity);
        crop.setPricePerKg(price);
    }

    // Remove crop
    public void removeCrop(int cropId) {
        if (!cropRepository.deleteById(cropId)) {
            throw new CropNotFoundException("Crop not found");
        }
    }

    // Place order
    public Order placeOrder(int buyerId, int cropId, double quantity) {

        if (!buyers.containsKey(buyerId)) {
            throw new IllegalArgumentException("Buyer not found");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new CropNotFoundException("Crop not found"));

        if (crop.getQuantity() < quantity) {
            throw new InsufficientQuantityException(
                    "Only " + crop.getQuantity() + " kg available");
        }

        double total = quantity * crop.getPricePerKg();

        crop.setQuantity(crop.getQuantity() - quantity);

        Order order = new Order(orderId.getAndIncrement(),
                buyerId, cropId, quantity, total);

        orderRepository.save(order);
        return order;
    }

    // View order history
    public List<Order> getBuyerOrders(int buyerId) {
        if (!buyers.containsKey(buyerId)) {
            throw new IllegalArgumentException("Buyer not found");
        }
        return orderRepository.findByBuyerId(buyerId);
    }

    // View all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Update order status
    public void updateOrderStatus(int orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setStatus(status);
    }
}
