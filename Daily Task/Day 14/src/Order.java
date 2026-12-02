
import java.util.List;

public class Order {
    private int orderId;
    private String customerName;
    private String category;
    private List<String> products;
    private double totalAmount;
    private String status;

    public Order(int orderId, String customerName, String category,
                 List<String> products, double totalAmount, String status) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.category = category;
        this.products = products;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCategory() {
        return category;
    }

    public List<String> getProducts() {
        return products;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }
}
