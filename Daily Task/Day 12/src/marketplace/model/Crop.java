
package marketplace.model;

import java.util.Objects;

public class Crop {
    private final int id;
    private final int farmerId;
    private final String name;
    private final String category;
    private double quantity;
    private double pricePerKg;

    public Crop(int id, int farmerId, String name, String category,
                double quantity, double pricePerKg) {

        if (id <= 0 || farmerId <= 0 || name == null || name.isBlank()
                || category == null || category.isBlank()
                || quantity <= 0 || pricePerKg <= 0) {
            throw new IllegalArgumentException("Invalid crop details");
        }

        this.id = id;
        this.farmerId = farmerId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.pricePerKg = pricePerKg;
    }

    public int getId() { return id; }
    public int getFarmerId() { return farmerId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getQuantity() { return quantity; }
    public double getPricePerKg() { return pricePerKg; }

    public void setQuantity(double quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Invalid quantity");
        this.quantity = quantity;
    }

    public void setPricePerKg(double pricePerKg) {
        if (pricePerKg <= 0) throw new IllegalArgumentException("Invalid price");
        this.pricePerKg = pricePerKg;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Crop other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Crop ID: " + id + ", Farmer ID: " + farmerId
                + ", Name: " + name + ", Category: " + category
                + ", Quantity: " + quantity + " kg, Price/kg: ₹" + pricePerKg;
    }
}
