
package com.charumathi.app;

public class DiscountCalculator {

    public double calculateFinalPrice(double originalPrice, double discountPercent) {

        if (originalPrice < 0) {
            throw new IllegalArgumentException("Original price cannot be negative");
        }

        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }

        double discountAmount = originalPrice * discountPercent / 100.0;

        return originalPrice - discountAmount;
    }
}
