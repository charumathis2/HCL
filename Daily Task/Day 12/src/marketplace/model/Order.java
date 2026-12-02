
package marketplace.model;

import java.time.LocalDate;

public class Order {
    private final int id;
    private final int buyerId;
    private final int cropId;
    private final double quantity;
    private final double totalPrice;
    private final LocalDate orderDate;
    private OrderStatus status;

    public Order(int id, int buyerId, int cropId,
                 double quantity, double totalPrice) {
        if (id <= 0 || buyerId <= 0 || cropId <= 0
                || quantity <= 0 || totalPrice <= 0) {
            throw new IllegalArgumentException("Invalid order details");
        }

        this.id = id;
        this.buyerId = buyerId;
        this.cropId = cropId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.orderDate = LocalDate.now();
        this.status = OrderStatus.PLACED;
    }

    public int getId() { return id; }
    public int getBuyerId() { return buyerId; }
    public int getCropId() { return cropId; }
    public double getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public LocalDate getOrderDate() { return orderDate; }
    public OrderStatus getStatus() { return status; }

    public void setStatus(OrderStatus status) {
        if (status == null) throw new IllegalArgumentException("Status cannot be null");
        this.status = status;
    }

    @Override
    public String toString() {
        return "Order ID: " + id + ", Buyer ID: " + buyerId
                + ", Crop ID: " + cropId + ", Quantity: " + quantity
                + " kg, Total: ₹" + totalPrice
                + ", Date: " + orderDate + ", Status: " + status;
    }
}
